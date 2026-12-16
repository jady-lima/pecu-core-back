package com.pecucore.system;

import com.pecucore.system.core.extensao.AplicacaoAgroCore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regras de arquitetura do framework AgroCore:
 * - core/ é o núcleo; cada aplicação (bovinos/, equinos/, ...) fica no próprio pacote;
 * - o núcleo não conhece nenhuma aplicação, e as aplicações não se conhecem entre si;
 * - toda aplicação é ligada pela propriedade agrocore.aplicacao e descoberta sozinha:
 *   criar uma aplicação não exige mudar o núcleo nem o SystemApplication.
 */
@DisplayName("Arquitetura: núcleo e aplicações do framework")
class ArquiteturaPacotesTest {

    private static final Path RAIZ = ModulosAgroCore.RAIZ;

    @Test
    @DisplayName("Toda classe fica no núcleo ou no pacote de uma aplicação")
    void todaClasseFicaNoNucleoOuNumaAplicacao() throws IOException {
        List<Path> permitidos = Stream.concat(
                        Stream.of(ModulosAgroCore.NUCLEO),
                        ModulosAgroCore.pacotesDasAplicacoes().stream())
                .map(RAIZ::resolve)
                .toList();

        List<String> foraDoLugar;

        try (Stream<Path> arquivos = Files.walk(RAIZ)) {
            foraDoLugar = arquivos
                    .filter(arquivo -> arquivo.toString().endsWith(".java"))
                    .filter(arquivo -> permitidos.stream().noneMatch(arquivo::startsWith))
                    .filter(arquivo -> !arquivo.getFileName().toString().equals("SystemApplication.java"))
                    .map(arquivo -> RAIZ.relativize(arquivo).toString())
                    .sorted()
                    .toList();
        }

        assertTrue(foraDoLugar.isEmpty(),
                "Classes fora do núcleo e das aplicações " + permitidos + ": " + foraDoLugar);
    }

    @Test
    @DisplayName("O núcleo não depende de nenhuma aplicação")
    void nucleoNaoDependeDeNenhumaAplicacao() throws IOException {
        Map<String, Set<String>> dependencias =
                referenciasPara(ModulosAgroCore.NUCLEO, ModulosAgroCore.pacotesDasAplicacoes());

        assertTrue(dependencias.isEmpty(),
                "O núcleo referencia classes de aplicações: " + dependencias);
    }

    @Test
    @DisplayName("Uma aplicação não depende de outra aplicação")
    void aplicacoesNaoDependemUmasDasOutras() throws IOException {
        Map<String, Set<String>> dependencias = new TreeMap<>();

        for (String aplicacao : ModulosAgroCore.pacotesDasAplicacoes()) {
            List<String> outras = ModulosAgroCore.pacotesDasAplicacoes().stream()
                    .filter(outra -> !outra.equals(aplicacao))
                    .toList();

            dependencias.putAll(referenciasPara(aplicacao, outras));
        }

        assertTrue(dependencias.isEmpty(),
                "Aplicações referenciando outras aplicações: " + dependencias);
    }

    @Test
    @DisplayName("O SystemApplication não conhece nenhuma aplicação: elas são descobertas sozinhas")
    void systemApplicationNaoReferenciaAplicacoes() throws IOException {
        String conteudo = Files.readString(RAIZ.resolve("SystemApplication.java"), StandardCharsets.UTF_8);
        Pattern referencia = Pattern.compile(ModulosAgroCore.BASE.replace(".", "\\.")
                + "\\.(" + String.join("|", ModulosAgroCore.pacotesDasAplicacoes()) + ")\\.[\\w.*]+");
        Matcher matcher = referencia.matcher(conteudo);
        boolean referenciaAplicacao = matcher.find();

        assertFalse(referenciaAplicacao,
                "O SystemApplication referencia uma aplicação: " + (referenciaAplicacao ? matcher.group() : ""));
    }

    @Test
    @DisplayName("Toda aplicação tem exatamente uma configuração ligada por agrocore.aplicacao")
    void todaAplicacaoTemConfiguracaoAtivavel() {
        List<String> problemas = new ArrayList<>();

        for (String pacote : ModulosAgroCore.pacotesDasAplicacoes()) {
            List<Class<?>> configuracoes = configuracoesAtivadasPor(pacote);

            if (configuracoes.size() != 1) {
                problemas.add(pacote + ": esperada 1 classe com @AplicacaoAgroCore(\"" + pacote
                        + "\"), encontradas " + configuracoes);
            }
        }

        assertTrue(problemas.isEmpty(), String.join("; ", problemas));
    }

    // ---------- Auxiliares ----------

    /** Para cada arquivo do pacote de origem, as referências (import ou nome completo) aos pacotes de destino. */
    private static Map<String, Set<String>> referenciasPara(String origem, List<String> destinos) throws IOException {
        Map<String, Set<String>> encontradas = new TreeMap<>();
        Path pastaOrigem = RAIZ.resolve(origem);

        if (destinos.isEmpty() || !Files.isDirectory(pastaOrigem)) {
            return encontradas;
        }

        Pattern referencia = Pattern.compile(
                ModulosAgroCore.BASE.replace(".", "\\.") + "\\.(" + String.join("|", destinos) + ")\\.[\\w.*]+");

        try (Stream<Path> arquivos = Files.walk(pastaOrigem)) {
            for (Path arquivo : arquivos.filter(a -> a.toString().endsWith(".java")).toList()) {
                String conteudo = Files.readString(arquivo, StandardCharsets.ISO_8859_1);
                Matcher matcher = referencia.matcher(conteudo);

                while (matcher.find()) {
                    encontradas
                            .computeIfAbsent(RAIZ.relativize(arquivo).toString(), chave -> new TreeSet<>())
                            .add(matcher.group());
                }
            }
        }

        return encontradas;
    }

    private static List<Class<?>> configuracoesAtivadasPor(String aplicacao) {
        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        // O scanner respeita @Conditional: sem agrocore.aplicacao, a CondicaoAplicacaoAgroCore descarta a classe.
        // Simulando a propriedade, o teste também prova que a configuração é ligada por ela.
        scanner.setEnvironment(new MockEnvironment().withProperty("agrocore.aplicacao", aplicacao));
        scanner.addIncludeFilter(new AnnotationTypeFilter(AplicacaoAgroCore.class));

        String pacote = ModulosAgroCore.BASE + "." + aplicacao;
        List<Class<?>> configuracoes = new ArrayList<>();

        for (BeanDefinition definicao : scanner.findCandidateComponents(pacote)) {
            Class<?> classe = ClassUtils.resolveClassName(definicao.getBeanClassName(), null);
            AplicacaoAgroCore anotacao = classe.getAnnotation(AplicacaoAgroCore.class);

            if (anotacao != null && anotacao.value().equals(aplicacao)) {
                configuracoes.add(classe);
            }
        }

        return configuracoes;
    }
}