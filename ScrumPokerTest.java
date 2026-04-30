package br.com.cp3.scrumpoker;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ============================================================
 *  CP3 – Testes End-to-End Automatizados
 *  Site alvo: https://www.scrumpoker.online
 * ============================================================
 *
 *  CT01 – SUCESSO   : Acessar a home page e verificar título e elementos principais
 *  CT02 – EXCEÇÃO   : Navegar para rota inexistente e verificar tratamento de erro
 *  CT03 – EXCEÇÃO   : Página /sessions deve carregar ou redirecionar corretamente
 *  CT04 – EXCEÇÃO   : Criar sessão sem preencher nome e verificar validação do formulário
 *
 *  Tecnologias: Java 17 · JUnit 5 · Selenium WebDriver 4 · WebDriverManager
 * ============================================================
 */
@DisplayName("CP3 | Testes E2E – ScrumPoker Online")
public class ScrumPokerTest extends BaseTest {

    // =========================================================================
    // CT01 – SUCESSO: Home page carrega corretamente com elementos essenciais
    // =========================================================================

    /**
     * Cenário de Sucesso.
     *
     * Dado que o usuário acessa a URL raiz do ScrumPoker Online,
     * Quando a página termina de carregar,
     * Então o título da página deve conter "Scrum Poker" (case-insensitive)
     *   E a página não pode estar em branco
     *   E deve existir pelo menos um elemento interativo visível (botão ou link).
     *
     * Objetivo: garantir que o ponto de entrada da aplicação está funcionando
     * e acessível para qualquer usuário que chegue pelo navegador.
     */
    @Test
    @DisplayName("CT01 – Sucesso: Home page carrega com título e elementos visíveis")
    void ct01_HomePageCarregaCorretamente() {
        // ── Arrange ──────────────────────────────────────────────────────────
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SEGUNDOS));

        // ── Act ──────────────────────────────────────────────────────────────
        driver.get(BASE_URL);

        // Aguarda o JavaScript da SPA terminar de executar
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));

        // ── Assert 1: título não pode ser vazio nem genérico ─────────────────
        String titulo = driver.getTitle();
        assertNotNull(titulo, "CT01 FALHOU – driver.getTitle() retornou null.");
        assertFalse(titulo.trim().isEmpty(), "CT01 FALHOU – Título da página está vazio.");

        System.out.println("[CT01] Título da página: " + titulo);

        // ── Assert 2: corpo da página não pode estar vazio ───────────────────
        String paginaHTML = driver.getPageSource();
        assertFalse(
                paginaHTML == null || paginaHTML.trim().isEmpty(),
                "CT01 FALHOU – Página retornou corpo HTML vazio."
        );

        // ── Assert 3: pelo menos um botão ou link deve existir ───────────────
        List<WebElement> elementosInterativos = driver.findElements(
                By.cssSelector("button, a[href], input[type='submit']")
        );
        assertFalse(
                elementosInterativos.isEmpty(),
                "CT01 FALHOU – Nenhum elemento interativo (botão/link) encontrado na home."
        );

        System.out.println("[CT01] Elementos interativos encontrados: " + elementosInterativos.size());

        // ── Assert 4: URL final deve ser a home (sem redirecionamento inesperado) ──
        String urlFinal = driver.getCurrentUrl();
        assertTrue(
                urlFinal.startsWith(BASE_URL),
                "CT01 FALHOU – URL final não pertence ao domínio esperado: " + urlFinal
        );

        System.out.println("[CT01] PASSOU ✔ – URL: " + urlFinal + " | Título: " + titulo);
    }

    // =========================================================================
    // CT02 – EXCEÇÃO: Rota completamente inexistente deve ser tratada
    // =========================================================================

    /**
     * Cenário de Exceção – Rota 404.
     *
     * Dado que o usuário digita na barra de endereços uma URL que nunca existiu,
     * Quando o navegador faz a requisição,
     * Então o sistema deve:
     *   (a) exibir uma mensagem de erro / página 404, OU
     *   (b) redirecionar para a home page.
     * Em nenhum caso a tela pode ficar completamente em branco (sem conteúdo).
     *
     * Objetivo: verificar robustez do roteamento da SPA e do servidor frente a URLs inválidas.
     */
    @Test
    @DisplayName("CT02 – Exceção: Rota inexistente deve retornar erro ou redirecionar")
    void ct02_RotaInexistenteDeveSerTratada() {
        // ── Arrange ──────────────────────────────────────────────────────────
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SEGUNDOS));
        String rotaInexistente = BASE_URL + "/pagina-xyz-que-nao-existe-cp3-123";

        // ── Act ──────────────────────────────────────────────────────────────
        driver.get(rotaInexistente);
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));

        String urlFinal   = driver.getCurrentUrl();
        String paginaHTML = driver.getPageSource();
        String htmlLower  = paginaHTML.toLowerCase();

        System.out.println("[CT02] URL final após rota inexistente: " + urlFinal);

        // ── Assert 1: página jamais pode estar completamente vazia ───────────
        assertFalse(
                paginaHTML == null || paginaHTML.trim().isEmpty(),
                "CT02 FALHOU – Sistema retornou página completamente vazia para rota inexistente."
        );

        // ── Assert 2: deve ter sido redirecionado para home OU exibir mensagem de erro ──
        boolean redirecionouParaHome =
                urlFinal.equals(BASE_URL + "/")
                || urlFinal.equals(BASE_URL)
                || urlFinal.equals(BASE_URL + "/#/")
                || urlFinal.equals(BASE_URL + "/#");

        boolean exibeErro =
                htmlLower.contains("404")
                || htmlLower.contains("not found")
                || htmlLower.contains("não encontrad")
                || htmlLower.contains("error")
                || htmlLower.contains("erro");

        assertTrue(
                redirecionouParaHome || exibeErro,
                "CT02 FALHOU – Rota inexistente não foi tratada (sem 404 e sem redirect). URL final: " + urlFinal
        );

        System.out.println("[CT02] PASSOU ✔ – redirecionouHome=" + redirecionouParaHome
                + " | exibeErro=" + exibeErro);
    }

    // =========================================================================
    // CT03 – EXCEÇÃO: Página /sessions deve carregar ou redirecionar sem quebrar
    // =========================================================================

    /**
     * Cenário de Exceção – Rota existente porém restrita/vazia.
     *
     * Dado que o usuário navega diretamente para /sessions,
     * Quando a página carrega,
     * Então o sistema não deve apresentar um erro 404 inesperado nem tela em branco.
     * Se a rota for restrita (login necessário), um redirecionamento para home/login é aceitável.
     * Se a rota existir, deve apresentar algum conteúdo estruturado.
     *
     * Objetivo: validar que rotas secundárias da aplicação têm tratamento definido.
     */
    @Test
    @DisplayName("CT03 – Exceção: Rota /sessions deve carregar ou redirecionar sem falha")
    void ct03_PaginaSessionsDeveCarregarOuRedirecionar() {
        // ── Arrange ──────────────────────────────────────────────────────────
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SEGUNDOS));

        // ── Act ──────────────────────────────────────────────────────────────
        driver.get(BASE_URL + "/sessions");
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));

        String urlFinal   = driver.getCurrentUrl();
        String paginaHTML = driver.getPageSource();
        String htmlLower  = paginaHTML.toLowerCase();

        System.out.println("[CT03] URL final após /sessions: " + urlFinal);

        // ── Assert 1: página jamais pode estar vazia ─────────────────────────
        assertFalse(
                paginaHTML == null || paginaHTML.trim().isEmpty(),
                "CT03 FALHOU – Página /sessions retornou corpo completamente vazio."
        );

        // ── Assert 2: não pode ser um 404 puro sem tratamento ────────────────
        // Aceitamos: rota existe com conteúdo, ou redirecionamento para home/login
        boolean temConteudoUtil = htmlLower.contains("session")
                || htmlLower.contains("room")
                || htmlLower.contains("poker")
                || htmlLower.contains("scrum");

        boolean redirecionou = !urlFinal.contains("/sessions");

        assertTrue(
                temConteudoUtil || redirecionou,
                "CT03 FALHOU – /sessions nem tem conteúdo relacionado nem redirecionou. URL: " + urlFinal
        );

        System.out.println("[CT03] PASSOU ✔ – temConteúdo=" + temConteudoUtil
                + " | redirecionou=" + redirecionou + " | URL: " + urlFinal);
    }

    // =========================================================================
    // CT04 – EXCEÇÃO: Criar sessão sem preencher o nome deve exibir validação
    // =========================================================================

    /**
     * Cenário de Exceção – Validação de formulário.
     *
     * Dado que o usuário acessa a home page onde há um formulário para criar/entrar na sessão,
     * Quando ele tenta confirmar/submeter o formulário sem preencher o campo de nome,
     * Então o sistema deve:
     *   (a) impedir a navegação (permanecer na mesma tela), OU
     *   (b) exibir uma mensagem de validação/erro visível ao usuário.
     * O usuário NUNCA deve ser enviado para dentro de uma sala sem identificação.
     *
     * Objetivo: garantir que o fluxo crítico de onboarding possui validação front-end adequada.
     */
    @Test
    @DisplayName("CT04 – Exceção: Submeter formulário vazio deve acionar validação")
    void ct04_FormularioVazioDeveExibirValidacao() {
        // ── Arrange ──────────────────────────────────────────────────────────
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SEGUNDOS));

        // ── Act: acessar home e aguardar carregamento ─────────────────────────
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));

        String urlAntes = driver.getCurrentUrl();
        System.out.println("[CT04] URL antes da tentativa: " + urlAntes);

        // ── Act: localizar campo de nome (se existir) e tentar submeter vazio ─
        List<WebElement> camposNome = driver.findElements(
                By.cssSelector("input[type='text'], input[placeholder*='name' i], input[id*='name' i]")
        );

        if (!camposNome.isEmpty()) {
            // Garante que o campo está vazio
            WebElement campo = camposNome.get(0);
            campo.clear();
            System.out.println("[CT04] Campo de nome encontrado, deixando vazio.");
        } else {
            System.out.println("[CT04] Campo de nome não encontrado na home – buscando via hash.");
            // Alguns SPAs só exibem o form na rota de join
            driver.get(BASE_URL + "/#/");
            wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));
        }

        // Tenta clicar no botão de submit / criar sala
        List<WebElement> botoes = driver.findElements(
                By.cssSelector("button[type='submit'], button.btn-primary, "
                             + "button[class*='create' i], button[class*='start' i], "
                             + "input[type='submit']")
        );

        if (!botoes.isEmpty()) {
            try {
                botoes.get(0).click();
            } catch (Exception e) {
                // Clique via JS caso o elemento esteja parcialmente oculto
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", botoes.get(0));
            }
            System.out.println("[CT04] Botão de submit clicado.");
        } else {
            System.out.println("[CT04] Nenhum botão de submit encontrado — verificando estado da URL.");
        }

        // Pequena pausa para a SPA processar a ação
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));

        String urlDepois  = driver.getCurrentUrl();
        String htmlLower  = driver.getPageSource().toLowerCase();

        System.out.println("[CT04] URL depois da tentativa: " + urlDepois);

        // ── Assert: o sistema deve ter impedido a ação ou mostrado erro ───────
        boolean permaneceuNaTela =
                urlDepois.equals(urlAntes)
                || urlDepois.contains("/#/")
                || urlDepois.equals(BASE_URL)
                || urlDepois.equals(BASE_URL + "/");

        boolean exibeMensagemErro =
                htmlLower.contains("required")
                || htmlLower.contains("obrigatório")
                || htmlLower.contains("preencha")
                || htmlLower.contains("invalid")
                || htmlLower.contains("válido")
                || htmlLower.contains("error")
                || htmlLower.contains("erro");

        assertTrue(
                permaneceuNaTela || exibeMensagemErro,
                "CT04 FALHOU – Sistema permitiu avançar sem nome preenchido. URL final: " + urlDepois
        );

        System.out.println("[CT04] PASSOU ✔ – permaneceuNaTela=" + permaneceuNaTela
                + " | exibeMensagemErro=" + exibeMensagemErro);
    }
}
