# Cata-SP Mobile 🗑️

> **Coleta urbana de resíduos** — Aplicativo Android para consulta do cronograma do Cata-Bagulho em São Paulo.

---

## 📋 Sobre o Projeto

O **Cata-SP** é um aplicativo Android nativo desenvolvido em Java que permite ao cidadão paulistano consultar as datas do serviço **Cata-Bagulho** (coleta de resíduos volumosos) em sua rua. O usuário seleciona sua zona (Norte, Sul, Leste, Oeste ou Centro) e informa o CEP para visualizar o cronograma de próximas coletas.

---

## 🛠️ Ambiente de Desenvolvimento

| Item | Versão / Valor |
|---|---|
| **IDE** | Android Studio Meerkat 2024.3.2 (ou superior) |
| **Android Gradle Plugin (AGP)** | 9.1.1 |
| **Gradle** | 9.3.1 |
| **JDK** | JBR 21 (JetBrains Runtime 21) |
| **Java Source/Target Compatibility** | Java 11 (`VERSION_11`) |
| **Compile SDK** | 36 (Android 16) |
| **Min SDK** | 33 (Android 13) |
| **Target SDK** | 36 |
| **Version Code** | 1 |
| **Version Name** | 1.0 |

---

## 📁 Estrutura do Projeto

```
cata-sp-mobile-master/
├── app/
│   ├── build.gradle.kts              # Configurações de build do módulo app
│   ├── proguard-rules.pro            # Regras de ofuscação (ProGuard)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # Manifesto — Activities e permissões
│       │   ├── java/com/example/catasp/
│       │   │   ├── MainActivity.java      # Tela inicial — busca por zona/CEP
│       │   │   └── ViewActivity.java      # Tela de resultados — cronograma
│       │   └── res/
│       │       ├── drawable/         # Ícones e backgrounds (XML vetorial)
│       │       ├── layout/           # Layouts das telas (XML)
│       │       │   ├── activity_main.xml
│       │       │   └── activity_view.xml
│       │       ├── menu/
│       │       │   └── bottom_nav_menu.xml  # Menu de navegação inferior
│       │       ├── mipmap-*/         # Ícones do launcher em múltiplas densidades
│       │       ├── values/
│       │       │   ├── colors.xml    # Paleta de cores
│       │       │   ├── strings.xml   # Textos e strings localizáveis
│       │       │   └── themes.xml    # Tema Material3 (DayNight)
│       │       └── values-night/
│       │           └── themes.xml    # Tema escuro
│       ├── androidTest/              # Testes instrumentados (Espresso)
│       └── test/                     # Testes unitários (JUnit)
├── gradle/
│   ├── libs.versions.toml            # Catálogo de versões de dependências
│   ├── gradle-daemon-jvm.properties  # JVM toolchain do daemon Gradle
│   └── wrapper/
│       └── gradle-wrapper.properties # Configuração do Gradle Wrapper
├── build.gradle.kts                  # Build script raiz do projeto
├── settings.gradle.kts               # Configuração de módulos e repositórios
└── gradle.properties                 # Propriedades globais do Gradle
```

---

## 📦 Dependências

Todas as versões são gerenciadas pelo **Version Catalog** em `gradle/libs.versions.toml`.

| Biblioteca | Versão | Uso |
|---|---|---|
| `androidx.appcompat` | 1.7.1 | Compatibilidade retroativa de UI |
| `com.google.android.material` | 1.13.0 | Componentes Material Design 3 |
| `androidx.activity` | 1.13.0 | `AppCompatActivity` e Edge-to-Edge |
| `androidx.constraintlayout` | 2.2.1 | Layouts responsivos |
| `junit` | 4.13.2 | Testes unitários |
| `androidx.test.ext:junit` | 1.3.0 | Extensões JUnit para Android |
| `androidx.test.espresso:core` | 3.7.0 | Testes de UI instrumentados |

---

## 🎨 Design & Tema

O app utiliza **Material Design 3** (`Theme.Material3.DayNight.NoActionBar`) com suporte a tema claro e escuro.

### Paleta de Cores Principal

| Nome | Hex | Uso |
|---|---|---|
| `primary` | `#1B5E20` | Verde escuro — cor principal |
| `primary_medium` | `#2E7D32` | Verde médio |
| `primary_light` | `#A5D6A7` | Verde claro |
| `background` | `#F0F4F0` | Fundo das telas |
| `text_primary` | `#1B2A1C` | Texto principal |
| `text_secondary` | `#546E7A` | Texto secundário |

---

## 📱 Telas e Navegação

### `MainActivity` — Tela Inicial
- Hero banner com gradiente verde e localização "São Paulo · SP"
- Chips informativos: **Gratuito**, **Sem cadastro**, **Dados atualizados**
- Formulário de busca com seleção de **Região** (Zona Norte/Sul/Leste/Oeste/Centro) e campo de **CEP**
- Seção "Como funciona" com 3 passos explicativos
- Botão **"Consultar Cronograma"** navega para `ViewActivity`
- Suporte a **Edge-to-Edge** (sem ActionBar)

### `ViewActivity` — Tela de Resultados
- Banner de sucesso com região e CEP confirmados
- Endereço confirmado com rua, bairro e CEP
- Listagem de **próximas coletas** com datas e tag "Próxima"
- Detalhes da operação: horário (07h00), turno (diurno), frequência (mensal)
- Botão **"Fazer nova consulta"** e botão de voltar (`btn_back`)

### Navegação Inferior (`BottomNavigationView`)
Presente em ambas as telas com 3 itens:

| Item | Ícone | Destino |
|---|---|---|
| **Início** (`nav_home`) | `ic_home` | `MainActivity` |
| **Agenda** (`nav_calendar`) | `ic_calendar` | `ViewActivity` |
| **Sobre** (`nav_about`) | `ic_info` | *(implementação futura)* |

---

## ⚙️ Configurações de Build

### `app/build.gradle.kts`
```kotlin
namespace = "com.example.catasp"
compileSdk = release(36) { minorApiLevel = 1 }
minSdk = 33
targetSdk = 36
applicationId = "com.example.catasp"
```

### `gradle/wrapper/gradle-wrapper.properties`
```properties
distributionUrl=https://services.gradle.org/distributions/gradle-9.3.1-bin.zip
```

### Repositórios (`settings.gradle.kts`)
- `google()` — artefatos Android/Google
- `mavenCentral()` — dependências gerais
- `gradlePluginPortal()` — plugins Gradle

---

## 🚀 Como Executar

### Pré-requisitos
- **Android Studio Meerkat 2024.3.2** ou superior
- **JDK 21** (JetBrains Runtime — instalado automaticamente pelo Android Studio)
- Dispositivo físico com **Android 13+** (API 33) ou emulador configurado

### Passos

1. **Clone ou extraia** o repositório na sua máquina local.

2. **Abra no Android Studio:**
   `File → Open` → selecione a pasta `cata-sp-mobile-master`

3. **Aguarde a sincronização do Gradle** — o Android Studio baixará automaticamente as dependências e o Gradle 9.3.1.

4. **Execute o app:**
   - Selecione um dispositivo/emulador (API 33+) na barra de ferramentas
   - Clique em **Run ▶** ou use `Shift + F10`

### Build pela linha de comando
```bash
# Build debug
./gradlew assembleDebug

# Build release
./gradlew assembleRelease

# Rodar testes unitários
./gradlew test

# Rodar testes instrumentados (requer dispositivo/emulador)
./gradlew connectedAndroidTest
```

---

## 🧪 Testes

| Tipo | Localização | Framework |
|---|---|---|
| Unitários | `app/src/test/java/com/example/catasp/ExampleUnitTest.java` | JUnit 4 |
| Instrumentados | `app/src/androidTest/java/com/example/catasp/ExampleInstrumentedTest.java` | Espresso |

---

## 🔒 Configurações de Segurança

- **`backup_rules.xml`** — define regras de backup de dados do app
- **`data_extraction_rules.xml`** — controla extração de dados no Android 12+
- **ProGuard** — configurado mas com `isMinifyEnabled = false` no build de release (ofuscação desativada)

---

## 🗺️ Caminhos Importantes

| Caminho | Descrição |
|---|---|
| `app/src/main/java/com/example/catasp/` | Código-fonte Java |
| `app/src/main/res/layout/` | XMLs de layout das telas |
| `app/src/main/res/values/strings.xml` | Todas as strings do app |
| `app/src/main/res/values/colors.xml` | Paleta de cores |
| `gradle/libs.versions.toml` | Controle centralizado de versões |
| `app/build.gradle.kts` | Configuração do módulo principal |

---

## 📌 Notas de Desenvolvimento

- A tela **"Sobre"** (`nav_about`) está reservada para implementação futura.
- Os dados exibidos em `ViewActivity` são atualmente **estáticos** (hardcoded via `strings.xml`). A integração com API de dados reais é uma evolução prevista.
- O app usa `EdgeToEdge.enable()` na `MainActivity` para suporte a telas sem bordas.
- O `applicationId` está como `com.example.catasp` — deve ser alterado antes de publicar na Play Store.

---

## 👥 Identificação do Projeto

| Campo | Valor |
|---|---|
| **Nome do App** | Cata-SP |
| **Package** | `com.example.catasp` |
| **Linguagem** | Java |
| **Plataforma** | Android |
| **Versão** | 1.0 (versionCode 1) |
