# Corrida Certa — copiloto para Uber, 99 e inDrive

App Android que lê a oferta de corrida na tela, calcula **R$/km, R$/hora, nota e lucro real** e mostra um
**cartão flutuante com semáforo** (verde = aceitar, amarelo = analisar, vermelho = rejeitar) por cima do app de corrida.
Funciona igual no **Uber Driver**, na **99 Motorista** e no **inDrive**, e guarda um histórico de todas as ofertas.

O app **só lê** a tela. Ele não aceita, não recusa e não toca em nada no app de corrida.
A leitura acontece no próprio celular e nada é enviado para a internet.

## Como funciona (engenharia reversa do RotaPro)

| Peça | Como o RotaPro faz | Como este app faz |
|---|---|---|
| Ler a oferta | Permissão de Acessibilidade | `CopilotService` (AccessibilityService) lê o texto de todas as janelas do Uber/99/inDrive |
| Entender a oferta | Lê valor, tempo, distância e nota | `OfferParser`: reconhece `R$ 64,04`, `6 min (2,4 km)`, `3 min · 1,2 km`, `800 m`, `1 h 5 min`, `4,88 (1850)`, `★ 4,92`, paradas, passageiro novo, dinheiro |
| Calcular | R$/km e R$/hora sobre busca + viagem | `Analyzer`: mesma conta (64,04 ÷ 43,4 km = 1,48; 64,04 ÷ 63 min = R$ 61/h) |
| Semáforo | Faixas definidas pelo motorista | Verde/amarelo por métrica; o cartão fica com a pior cor + regras de valor mínimo, busca máxima, parada etc. |
| Cartão flutuante | Sobreposição em cima do app | `Overlay` (janela de acessibilidade, não precisa de permissão extra). Arraste para mover, toque para fechar |
| Histórico | Por plataforma, aceitas/recusadas, médias | Aba Histórico com filtros, médias, gráfico de 7 dias, lucro por corrida e exportação CSV |
| Lucro real | Custo por km | Calculadora: combustível ÷ consumo + outros custos por km |

Também tem: aviso por voz, marcação automática de corrida aceita (quando você toca em Aceitar/Selecionar),
e um modo diagnóstico que mostra exatamente o texto lido, para ajustar se algum app mudar o visual.

## Instalar

1. Baixe o `CorridaCerta.apk` (na aba **Releases** do repositório, gerado automaticamente pelo GitHub Actions).
2. Abra o arquivo no celular e permita "instalar apps desconhecidos" para o navegador/arquivos.
3. Abra o Corrida Certa → **Ativar leitura de tela** → Acessibilidade → Apps instalados → Corrida Certa → Ativar.
   - Android 13+: se a opção estiver bloqueada, vá em **Informações do app → ⋮ → Permitir configurações restritas** e tente de novo.
4. Toque em **Mostrar cartão de teste** para posicionar o cartão.
5. Em **Ajustes**, defina suas faixas de R$/km, R$/hora, nota e o custo por km do seu carro.

Requisitos: Android 8.0 ou mais novo. Não existe versão para iPhone: o iOS não permite que um app leia a tela de outro.

## Compilar

Os arquivos ficam todos soltos na raiz do repositório. A cada envio para a branch `main`, o GitHub Actions
(`.github/workflows/build.yml`) coloca cada arquivo na pasta certa do projeto Android, roda os testes e publica o
`CorridaCerta.apk` em **Releases**.

O APK é assinado com a chave `corrida-certa.jks` (senha `corridacerta`), para que cada versão nova instale por cima
da anterior sem perder o histórico. Mantenha o repositório **privado**.

## Arquivos

| Arquivo | O que é |
|---|---|
| `OfferParser.java` | leitura do texto da oferta (Uber, 99, inDrive) |
| `Analyzer.java` | R$/km, R$/hora, lucro e semáforo |
| `Offer.java` | dados de uma oferta |
| `CopilotService.java` | serviço de acessibilidade que lê a tela |
| `Overlay.java` | cartão flutuante |
| `Store.java` | ajustes e histórico, guardados no celular |
| `MainActivity.java` | telas Início, Histórico e Ajustes |
| `OfferParserTest.java` | testes com textos reais das ofertas |
| `AndroidManifest.xml`, `copilot_service.xml`, `strings.xml`, `colors.xml`, `ic_launcher*.xml` | configuração e ícone |
| `build.gradle`, `app-build.gradle`, `settings.gradle`, `gradle.properties` | configuração da compilação |

## Se uma oferta não for reconhecida

Ative **Ajustes → Modo diagnóstico**, receba uma oferta, depois abra **Ver diagnóstico** e copie o texto.
Ele mostra o pacote do app e todas as linhas lidas: com isso dá para ajustar o `OfferParser` para o formato novo.

## Aviso

Os termos de uso do Uber e da 99 podem restringir ferramentas de terceiros. Este app só lê a tela e não
automatiza nada, mas o uso é por sua conta.
