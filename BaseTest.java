package br.com.cp3.scrumpoker;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Classe base para todos os testes E2E.
 *
 * Responsabilidades:
 *  - Configurar e baixar o ChromeDriver automaticamente via WebDriverManager
 *  - Instanciar o WebDriver antes de cada teste (modo headless por padrão)
 *  - Encerrar o WebDriver após cada teste (evita vazamento de recursos)
 *  - Centralizar URLs e constantes do projeto
 */
public abstract class BaseTest {

    // -------------------------------------------------------------------------
    // Constantes do projeto
    // -------------------------------------------------------------------------

    /** URL raiz do site alvo. */
    protected static final String BASE_URL = "https://www.scrumpoker.online";

    /**
     * URL de join de uma sessão pública de exemplo.
     * Substitua pelo hash de uma sessão real se necessário.
     */
    protected static final String JOIN_URL = BASE_URL + "/#/join/testcp3room";

    /** Timeout padrão para buscas de elemento e carregamento de página (segundos). */
    protected static final int TIMEOUT_SEGUNDOS = 15;

    // -------------------------------------------------------------------------
    // WebDriver compartilhado por teste
    // -------------------------------------------------------------------------

    /** Instância do WebDriver — recriada para cada método de teste. */
    protected WebDriver driver;

    // -------------------------------------------------------------------------
    // Setup / Teardown
    // -------------------------------------------------------------------------

    /**
     * Baixa/configura o ChromeDriver uma única vez para toda a suíte.
     * WebDriverManager detecta a versão do Chrome instalada e baixa o driver certo.
     */
    @BeforeAll
    static void configurarWebDriverManager() {
        WebDriverManager.chromedriver().setup();
    }

    /**
     * Cria uma instância limpa do ChromeDriver antes de cada teste.
     * Opções:
     *  - headless: roda sem janela gráfica (útil em CI/CD)
     *  - window-size: dimensão fixa para reprodutibilidade
     *  - disable-gpu: evita erros gráficos em modo headless
     *  - no-sandbox / disable-dev-shm-usage: necessário em ambientes Linux/Docker
     */
    @BeforeEach
    void iniciarDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");           // Chrome headless moderno
        options.addArguments("--window-size=1366,768");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--lang=pt-BR");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    /**
     * Fecha o browser e encerra o processo do ChromeDriver após cada teste.
     * O uso de {@code quit()} (e não {@code close()}) garante que todos os processos filho
     * também sejam terminados.
     */
    @AfterEach
    void encerrarDriver() {
        if (driver != null) {
            driver.quit();
        }
    }
}
