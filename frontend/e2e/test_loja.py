
import json
import os
import unittest
import uuid
from datetime import date, timedelta
from pathlib import Path
from urllib.request import urlopen, Request
from selenium import webdriver
from selenium.common.exceptions import (StaleElementReferenceException,
    ElementClickInterceptedException, ElementNotInteractableException)
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait, Select
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.service import Service

BASE = "http://127.0.0.1:14200"
API = "http://127.0.0.1:18080"
SENHA = "Demo12345!"
EVIDENCIAS = Path(__file__).parent / "evidencias"

def api(path, dados=None, token=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = Request(API + path, data=json.dumps(dados).encode() if dados is not None else None, headers=headers)
    with urlopen(req, timeout=15) as resposta:
        return json.load(resposta)

def cliente():
    email = "cliente-" + uuid.uuid4().hex + "@e2e.local"
    api("/usuarios", {"nome":"Cliente Selenium", "email":email,"senha":SENHA})
    return email

class LojaSeleniumTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):

        catalogo = api("/carros")
        cls.carro = next(v for v in catalogo if v["modelo"] == "Corolla E2E")
        api("/auth/login", {"email":"admin@e2e.local","senha":SENHA})
        with urlopen(BASE, timeout=10) as resposta:
            if resposta.status != 200:
                raise RuntimeError("Frontend E2E indisponível")
        EVIDENCIAS.mkdir(exist_ok=True)

    def setUp(self):
        opcoes = webdriver.ChromeOptions()
        if os.getenv("HEADLESS") == "1":
            opcoes.add_argument("--headless=new")
        opcoes.add_argument("--window-size=1440,1000")
        if os.getenv("CHROME_BINARY"):
            opcoes.binary_location = os.environ["CHROME_BINARY"]
        servico = Service(os.environ["CHROMEDRIVER"]) if os.getenv("CHROMEDRIVER") else Service()
        self.driver = webdriver.Chrome(service=servico, options=opcoes)
        self.wait = WebDriverWait(self.driver, 20, poll_frequency=0.2,
                                  ignored_exceptions=(StaleElementReferenceException,))
        self.addCleanup(self.driver.quit)
        self.addCleanup(self.evidencia)

    def evidencia(self):
        self.driver.save_screenshot(str(EVIDENCIAS / (self._testMethodName + ".png")))

    def abrir(self, path):
        self.driver.get(BASE + path)

    def visivel(self, seletor):
        return self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, seletor)))

    def clicar(self, seletor):

        def tentar(driver):
            try:
                elemento = driver.find_element(By.CSS_SELECTOR, seletor)
                if not elemento.is_displayed() or not elemento.is_enabled():
                    return False
                driver.execute_script("arguments[0].scrollIntoView({behavior:'instant',block:'center',inline:'center'});", elemento)

                elemento.click()
                return True
            except (StaleElementReferenceException, ElementClickInterceptedException,
                    ElementNotInteractableException):
                return False
        self.wait.until(tentar, message=f'Não foi possível clicar em {seletor}')

    def texto(self, seletor, texto):
        self.wait.until(EC.text_to_be_present_in_element((By.CSS_SELECTOR, seletor), texto))

    def login(self, email):
        self.abrir("/login")
        self.visivel('[formcontrolname="email"]').send_keys(email)
        self.visivel('[formcontrolname="senha"]').send_keys(SENHA)
        self.clicar('form button[type="submit"]')
        self.wait.until(lambda d: '/login' not in d.current_url)
        self.visivel('button.btn-ghost')
        botoes = self.driver.find_elements(By.CSS_SELECTOR, '.toast button')
        if botoes and botoes[0].is_displayed():
            botoes[0].click()

    def escolher_data(self, data):
        campo = self.visivel('[data-testid="booking-date"]')

        self.driver.execute_script("arguments[0].value=arguments[1];arguments[0].dispatchEvent(new Event('input',{bubbles:true}));arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", campo, data.isoformat())

    def dia_livre(self):
        dia = date.today() + timedelta(days=3)
        if dia.weekday() == 6:
            dia += timedelta(days=1)
        return dia

    def abrir_agenda(self):
        self.abrir(f'/veiculos/{self.carro["id"]}')
        self.clicar('[data-testid="schedule-link"]')
        self.visivel('[data-testid="booking-date"]')

    def cancelar(self, seletor='[data-testid="cancel-appointment"]'):
        self.clicar(seletor)
        self.wait.until(EC.alert_is_present()).accept()
        self.texto('[data-testid="appointment-message"]', 'Horário liberado')

    def test_01_catalogo_renderiza_e_filtra(self):
        self.abrir('/veiculos')
        self.visivel('app-vehicle-card')
        campo = self.visivel('input[name="modelo"]')
        campo.send_keys('Modelo inexistente E2E')
        self.clicar('form button[type="submit"]')
        self.texto('.empty-state h3', 'Nenhum veículo encontrado')
        campo = self.visivel('input[name="modelo"]')
        campo.clear()
        campo.send_keys('Corolla E2E')
        self.clicar('form button[type="submit"]')
        self.texto('.vehicle-card h3', 'Corolla E2E')
        self.texto('.results-count', '1 veículo(s)')
        self.clicar('.vehicle-card .round-arrow')
        self.visivel('[data-testid="schedule-link"]')

    def test_02_login_valida_campos_obrigatorios(self):
        self.abrir('/login')
        self.clicar('form button[type="submit"]')
        self.texto('.field-error', 'Informe um e-mail válido')
        self.assertIn('A senha é obrigatória', self.visivel('form').text)
        self.assertIn('/login', self.driver.current_url)

    def test_03_admin_valida_formulario_veiculo(self):
        self.login('admin@e2e.local')
        self.abrir('/admin/veiculos/novo')
        self.clicar('form button[type="submit"]')
        self.texto('.field-error', 'Marca obrigatória')
        self.assertIn('Modelo obrigatório', self.visivel('form').text)
        self.assertIn('/admin/veiculos/novo', self.driver.current_url)

    def test_04_cliente_nao_acessa_admin(self):
        self.login(cliente())
        self.abrir('/admin/agendamentos')
        self.wait.until(EC.url_contains('/acesso-negado'))
        self.texto('h1', 'Acesso restrito')

    def test_05_agenda_requer_data_e_horario(self):
        self.login(cliente())
        self.abrir_agenda()
        self.assertFalse(self.visivel('[data-testid="booking-submit"]').is_enabled())
        domingo = self.dia_livre()
        domingo += timedelta(days=(6 - domingo.weekday()) % 7)
        self.escolher_data(domingo)
        self.texto('[data-testid="no-slots"]', 'Não há horários disponíveis')
        self.assertFalse(self.visivel('[data-testid="booking-submit"]').is_enabled())
        self.escolher_data(self.dia_livre())
        self.visivel('[data-testid="slot-08:00"]')
        self.assertFalse(self.visivel('[data-testid="booking-submit"]').is_enabled())
        self.clicar('[data-testid="slot-08:00"]')
        # Aguardar o Angular refletir a seleção e habilitar o envio no DOM.
        self.wait.until(lambda d: d.find_element(By.CSS_SELECTOR, '[data-testid="slot-08:00"]').get_attribute('aria-pressed') == 'true' ,
            message='O horário das 08:00 não ficou selecionado')
        botao = self.wait.until(EC.element_to_be_clickable(
            (By.CSS_SELECTOR, '[data-testid="booking-submit"]')),
            message='O botão de confirmação não foi habilitado após selecionar o horário')
        self.assertTrue(botao.is_enabled())

    def test_06_agendar_conflito_e_cancelar_pela_interface(self):
        email = cliente()
        self.login(email)
        self.abrir_agenda()
        dia = self.dia_livre()
        self.escolher_data(dia)
        self.clicar('[data-testid="slot-14:00"]')
        self.clicar('[data-testid="booking-submit"]')
        self.texto('[data-testid="booking-success"]', 'Agendamento confirmado')
        self.abrir_agenda()
        self.escolher_data(dia)
        self.visivel('[data-testid="slot-14:30"]')
        self.assertEqual([], self.driver.find_elements(By.CSS_SELECTOR, '[data-testid="slot-14:00"]'))
        self.abrir('/meus-agendamentos')
        self.texto('tbody tr', 'Confirmado')
        self.cancelar()
        self.texto('tbody tr', 'Cancelado')
        self.abrir_agenda()
        self.escolher_data(dia)
        self.visivel('[data-testid="slot-14:00"]')

    def test_07_admin_consulta_filtra_e_cancela(self):
        email = cliente()
        token = api('/auth/login', {'email':email,'senha':SENHA})['token']
        dia = self.dia_livre()
        agendamento = api('/test-drives', {'carroId':self.carro['id'],'dataHora':dia.isoformat()+'T15:00:00'}, token)
        linha = '[data-testid="appointment-' + str(agendamento['id']) + '"]'
        self.login('admin@e2e.local')
        self.abrir('/admin/agendamentos')
        self.texto(linha, 'Cliente Selenium')
        campo = self.visivel('input[name="data"]')

        self.driver.execute_script("arguments[0].value=arguments[1];arguments[0].dispatchEvent(new Event('input',{bubbles:true}));arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", campo, (dia + timedelta(days=30)).isoformat())
        self.clicar('form button[type="submit"]')
        self.texto('.empty-state h3', 'Nenhum agendamento encontrado')
        campo = self.visivel('input[name="data"]')
        self.driver.execute_script("arguments[0].value=arguments[1];arguments[0].dispatchEvent(new Event('input',{bubbles:true}));arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", campo, dia.isoformat())
        self.wait.until(lambda d: any(o.get_attribute("value") == str(self.carro["id"]) for o in d.find_elements(By.CSS_SELECTOR, 'select[name="carroId"] option')))
        Select(self.visivel('select[name="carroId"]')).select_by_value(str(self.carro['id']))
        self.clicar('form button[type="submit"]')
        self.texto(linha, 'Confirmado')
        def linhas_filtradas(d):
            if d.find_elements(By.CSS_SELECTOR, '.loading-state'):
                return False
            linhas = d.find_elements(By.CSS_SELECTOR, 'tbody tr')
            textos = [tr.text for tr in linhas]
            return textos if textos and all(textos) else False
        textos = self.wait.until(linhas_filtradas)
        self.assertTrue(all('Corolla E2E' in texto for texto in textos))
        self.assertTrue(all(dia.strftime('%d/%m/%Y') in texto for texto in textos))
        self.cancelar(linha + ' [data-testid="cancel-appointment"]')
        self.texto(linha, 'Cancelado')

if __name__ == '__main__':
    unittest.main(verbosity=2)
