# PagSmart - Venda de Maquininhas

App Android nativo para venda de maquininhas de cartão, inspirado no PagBank. Construído com Jetpack Compose, Kotlin e arquitetura Clean Architecture.

---

## Índice

- [Pré-requisitos](#pré-requisitos)
- [Como rodar](#como-rodar)
- [Arquitetura](#arquitetura)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Fluxo de navegação](#fluxo-de-navegação)
- [Design System](#design-system)
- [Injeção de dependências](#injeção-de-dependências)
- [Camada de dados](#camada-de-dados)
- [Camada de domínio](#camada-de-domínio)
- [Camada de apresentação](#camada-de-apresentação)
- [Testes](#testes)
- [Convenções de código](#convenções-de-código)
- [API Backend](#api-backend)

---

## Pré-requisitos

- Android Studio Ladybug ou superior
- JDK 11+
- Gradle 9.4+
- Android SDK 36 (compileSdk)
- minSdk 26

## Como rodar

```bash
# Clone o projeto
git clone <repo-url>

# Abra no Android Studio e sincronize o Gradle
# Ou via terminal:
./gradlew assembleDebug

# Rodar testes unitários
./gradlew test

# Rodar testes instrumentados (requer emulador)
./gradlew connectedAndroidTest
```

---

## Arquitetura

O projeto segue **Clean Architecture** com 3 camadas:

```
┌─────────────────────────────────────────┐
│           UI (Presentation)             │
│  Composables + ViewModels + UiState     │
├─────────────────────────────────────────┤
│              Domain                     │
│  Use Cases + Entities + Repository IF   │
├─────────────────────────────────────────┤
│               Data                      │
│  Repository Impl + DTOs + API + Mapper  │
└─────────────────────────────────────────┘
```

**Regra de dependência:** camadas internas não conhecem as externas.
- `domain` não importa nada de `data` nem `ui`
- `data` implementa interfaces definidas em `domain`
- `ui` usa apenas Use Cases e modelos de `domain`

Exceção: `SessionManager` fica em `data.session` mas é usado por Use Cases — é uma decisão pragmática por ser state management simples.

---

## Estrutura de pastas

```
app/src/main/java/com/jlccaires/pagsmart/
├── data/                       # Camada de dados
│   ├── mapper/                 # DTOs ↔ Domain entities
│   │   └── Mappers.kt
│   ├── model/                  # DTOs (Data Transfer Objects)
│   │   └── Models.kt
│   ├── network/                # Retrofit API + Koin Module
│   │   ├── ApiService.kt
│   │   └── RetrofitClient.kt  (NetworkModule)
│   ├── repository/             # Implementação do Repository
│   │   └── PagSmartRepositoryImpl.kt
│   └── session/                # Gerenciamento de sessão
│       └── SessionManager.kt
├── di/                         # Configuração do Koin
│   └── AppModule.kt
├── domain/                     # Camada de domínio (pura Kotlin)
│   ├── common/                 # Utilitários compartilhados
│   │   └── Result.kt
│   ├── model/                  # Entidades de domínio
│   │   └── DomainModels.kt
│   ├── repository/             # Interface do Repository
│   │   └── PagSmartRepository.kt
│   └── usecase/                # Casos de uso
│       ├── AddAddressUseCase.kt
│       ├── GetAddressesUseCase.kt
│       ├── GetMachinesUseCase.kt
│       ├── GetProfileUseCase.kt
│       ├── LoginUseCase.kt
│       ├── LookupZipCodeUseCase.kt
│       └── PlaceOrderUseCase.kt
├── navigation/                 # Navegação (Compose Navigation)
│   └── NavGraph.kt
├── ui/                         # Camada de apresentação
│   ├── checkout/               # ViewModel compartilhado do fluxo de compra
│   │   └── CheckoutViewModel.kt
│   ├── conclusion/             # Tela de pedido confirmado
│   │   ├── ConclusionScreen.kt
│   │   └── ConclusionViewModel.kt
│   ├── confirmation/           # Tela de confirmação do produto
│   │   └── ProductConfirmationScreen.kt
│   ├── delivery/               # Tela de endereço de entrega
│   │   ├── DeliveryAddressScreen.kt
│   │   └── DeliveryViewModel.kt
│   ├── home/                   # Tela principal com tabs
│   │   └── HomeScreen.kt
│   ├── login/                  # Tela de login
│   │   ├── LoginScreen.kt
│   │   └── LoginViewModel.kt
│   ├── machines/               # Lista de maquininhas
│   │   ├── MachinesListScreen.kt
│   │   └── MachinesViewModel.kt
│   ├── profile/                # Tela de perfil
│   │   ├── ProfileScreen.kt
│   │   └── ProfileViewModel.kt
│   ├── theme/                  # Design System
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── util/                   # Utilitários de UI
│       └── CurrencyFormat.kt
├── MainActivity.kt
└── PagSmartApplication.kt      # Inicialização do Koin
```

---

## Fluxo de navegação

```
Login → Home (Tab: Maquininhas | Perfil)
                │
                ├── Seleciona produto → Confirmação → Endereço → Conclusão
                │                                                    │
                │                                                    └── Voltar para Home
                └── Perfil → Sair → Login
```

Rotas definidas em `NavGraph.kt`:
- `login` — tela inicial
- `home` — container com bottom tabs
- `confirmation/{machineId}` — detalhes e configuração do pedido
- `delivery` — seleção de endereço
- `conclusion` — confirmação final

---

## Design System

### Cores

| Nome | Hex | Uso |
|------|-----|-----|
| `PagBankGreen` | `#00A868` | Primary, botões, ícones ativos |
| `PagBankGreenDark` | `#008C57` | Gradientes, secondary |
| `Gray50` | `#F9FAFB` | Background de telas |
| `Gray100` | `#F3F4F6` | Background de imagens placeholder |
| `Gray200` | `#E5E7EB` | Dividers, borders |
| `Gray300` | `#D1D5DB` | Borders de inputs inativos |
| `Gray400` | `#9CA3AF` | Ícones terciários |
| `Gray500` | `#6B7280` | Texto secundário, tabs inativas |
| `Gray600` | `#4B5563` | Labels, subtítulos |
| `Gray700` | `#374151` | Texto de labels de input |
| `Gray800` | `#1F2937` | Texto principal |
| `SuccessGreen` | `#10B981` | Valores positivos (frete grátis, desconto) |
| `SuccessGreenLight` | `#D1FAE5` | Background de badges de taxa |
| `InfoBlue` | `#3B82F6` | Borders de banners informativos |
| `InfoBlueDark` | `#1E40AF` | Texto em banners informativos |
| `InfoBlueLight` | `#DBEAFE` | Background de banners informativos |
| `ErrorRed` | `#EF4444` | Erros, botão de logout |

### Tipografia

| Style | Tamanho | Peso | Uso |
|-------|---------|------|-----|
| `displayLarge` | 24sp | SemiBold | Títulos principais |
| `displayMedium` | 20sp | SemiBold | Preços, subtítulos |
| `displaySmall` | 18sp | SemiBold | Nomes de produto, headers |
| `bodyLarge` | 16sp | Normal | Texto grande |
| `bodyMedium` | 14sp | Normal | Texto padrão, labels |
| `bodySmall` | 12sp | Normal | Captions, erros |
| `labelSmall` | 10sp | Normal | Labels de tabs |

### Espaçamentos padrão

- `4.dp` — espaço mínimo
- `8.dp` — entre elementos inline
- `12.dp` — gap entre cards
- `16.dp` — padding de containers, gap entre seções
- `24.dp` — padding de headers
- `32.dp` — padding de cards principais (login)

### Raios de borda

- `6.dp` — badges pequenos
- `8.dp` — inputs, botões
- `12.dp` — cards
- `16.dp` — card principal do login, headers de sucesso

---

## Injeção de dependências

Usamos **Koin** com **Annotations** (KSP).

### Annotations disponíveis

| Annotation | Uso |
|-----------|-----|
| `@Single` | Singleton (Repository, SessionManager) |
| `@Factory` | Nova instância a cada injeção (Use Cases) |
| `@KoinViewModel` | ViewModel gerenciado pelo Koin |
| `@Module` | Módulo de configuração manual (NetworkModule) |
| `@ComponentScan` | Escaneia package automaticamente |

### Como funciona

1. `AppModule` escaneia todo o package `com.jlccaires.pagsmart`
2. `NetworkModule` provê `OkHttpClient`, `Retrofit`, `ApiService` via métodos `@Single`
3. O KSP gera o código do módulo em compile-time
4. `PagSmartApplication.onCreate()` inicializa o Koin

### Adicionar uma nova dependência

```kotlin
// Use Case
@Factory
class MeuUseCase(private val repository: PagSmartRepository) { ... }

// ViewModel
@KoinViewModel
class MeuViewModel(private val meuUseCase: MeuUseCase) : ViewModel() { ... }

// Na tela Compose
val viewModel: MeuViewModel = koinViewModel()
```

---

## Camada de dados

### DTOs (`data.model`)

Representam o formato exato do JSON da API. Usam `@SerializedName` para proteger contra mudanças de naming.

### ApiService (`data.network`)

Interface Retrofit com endpoints da API. Todos retornam `Response<T>` para permitir verificação de código HTTP.

### Repository (`data.repository`)

`PagSmartRepositoryImpl` implementa a interface `PagSmartRepository`:
- Converte DTOs em entidades de domínio usando Mappers
- Encapsula erros de rede com `safeApiCall` → `Result.Error`
- Adiciona "Bearer " ao token automaticamente

### Mappers (`data.mapper`)

Funções de extensão para converter entre DTOs e Domain models:
```kotlin
fun MachineDto.toDomain(): Machine
fun Address.toDto(): AddAddressRequestDto
```

---

## Camada de domínio

### Result wrapper (`domain.common`)

```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
}
```

Todos os Use Cases e o Repository retornam `Result<T>`. ViewModels fazem `when (result)` para tratar sucesso/erro.

### Entidades (`domain.model`)

Modelos puros Kotlin sem dependências de framework. Incluem:
- `User`, `Machine`, `Address`, `Order`, `ZipCodeInfo`
- `PaymentMethod` (sealed class: `Credit` | `Pix`)
- `CheckoutState` (estado do fluxo de compra)

### Use Cases (`domain.usecase`)

Cada Use Case tem uma única responsabilidade e implementa `operator fun invoke(...)`:

| Use Case | Responsabilidade |
|----------|-----------------|
| `LoginUseCase` | Autentica e salva token/user na sessão |
| `GetMachinesUseCase` | Lista maquininhas disponíveis |
| `GetProfileUseCase` | Carrega perfil (API ou cache) |
| `GetAddressesUseCase` | Lista endereços do usuário |
| `AddAddressUseCase` | Cadastra novo endereço |
| `PlaceOrderUseCase` | Cria pedido com validações |
| `LookupZipCodeUseCase` | Busca endereço por CEP |

---

## Camada de apresentação

### Padrão ViewModel + UiState

Cada tela segue o padrão:

```kotlin
data class XxxUiState(...)

@KoinViewModel
class XxxViewModel(...) : ViewModel() {
    private val _uiState = MutableStateFlow(XxxUiState())
    val uiState: StateFlow<XxxUiState> = _uiState.asStateFlow()
}
```

A tela coleta com `val state by viewModel.uiState.collectAsState()`.

### CheckoutViewModel (compartilhado)

É um ViewModel scoped à Activity que mantém o estado do fluxo de compra entre telas:
- Seleção de máquina
- Quantidade (1-10)
- Forma de pagamento (Credit/Pix com desconto de 5%)
- Endereço selecionado
- Cálculos automáticos (subtotal, desconto, total)

### Formatação de moeda

```kotlin
import com.jlccaires.pagsmart.ui.util.toBrazilianCurrency

val formatted = 24.90.toBrazilianCurrency() // "R$ 24,90"
```

---

## Testes

### Estrutura

```
app/src/test/         → Testes unitários (JVM local)
  └── unit/
      ├── CheckoutViewModelTest.kt
      ├── DeliveryViewModelTest.kt
      ├── MachinesViewModelTest.kt
      ├── PagSmartRepositoryTest.kt
      ├── ProfileViewModelTest.kt
      ├── SessionManagerTest.kt
      └── MainDispatcherRule.kt

app/src/androidTest/  → Testes de UI (device/emulador)
  └── ui/
      ├── LoginScreenTest.kt
      ├── HomeScreenTest.kt
      └── ProductConfirmationScreenTest.kt
```

### Bibliotecas de teste

| Biblioteca | Uso |
|-----------|-----|
| JUnit 4 | Framework de teste base |
| MockK | Mocking de classes/interfaces Kotlin |
| Coroutines Test | `runTest`, `advanceUntilIdle`, `MainDispatcherRule` |
| Turbine | Testes de Flow |
| Compose UI Test | Testes de UI com `createComposeRule()` |
| Koin Test | `startKoin`/`stopKoin` em testes instrumentados |

### MainDispatcherRule

Obrigatório em testes de ViewModels que usam coroutines:

```kotlin
@get:Rule
val mainDispatcherRule = MainDispatcherRule()
```

### Testes de UI com Koin

Os testes instrumentados usam `TestApplication` (sem Koin) + módulos de teste manuais:

```kotlin
@Before
fun setup() {
    try { stopKoin() } catch (_: Exception) {}
    startKoin { modules(testModule) }
}
```

---

## Convenções de código

### Nomenclatura

- **Packages**: minúsculo, sem underscores (`ui.machines`, `data.network`)
- **Classes**: PascalCase (`MachinesViewModel`, `PagSmartRepositoryImpl`)
- **Funções**: camelCase (`loadMachines`, `placeOrder`)
- **Constantes**: SCREAMING_SNAKE_CASE em companions, camelCase em `object`
- **DTOs**: sufixo `Dto` (`MachineDto`, `LoginResponseDto`)
- **Telas Compose**: sufixo `Screen` (`LoginScreen`, `HomeScreen`)
- **ViewModels**: sufixo `ViewModel`
- **Use Cases**: sufixo `UseCase`

### Padrões

- Use `sealed class` para estados finitos (UiState, PaymentMethod)
- Use `Result<T>` para retornos de Use Cases/Repository
- Use `StateFlow` para estado reativo (nunca `LiveData`)
- Use `koinViewModel()` para obter ViewModels em Composables
- Strings de UI sempre em `strings.xml`
- Cores sempre definidas em `Color.kt`
- Não use `!!` — prefira `?.let`, `when`, ou `?:` com fallback

### Git

- Branch principal: `main`
- Features: `feature/nome-da-feature`
- Bugfixes: `fix/descricao-do-bug`
- Commits em português, prefixo: `feat:`, `fix:`, `refactor:`, `test:`, `docs:`

---

## API Backend

Base URL: `https://private-anon-pagbank.apiary-mock.com/`

Documentação completa: `nucleodeai.apib` (formato API Blueprint)

### Endpoints principais

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/auth/login` | Login (retorna token JWT) |
| GET | `/machines` | Lista maquininhas |
| GET | `/machines/{id}` | Detalhes de uma maquininha |
| GET | `/user/profile` | Perfil do usuário (auth) |
| GET | `/user/addresses` | Lista endereços (auth) |
| POST | `/user/addresses` | Cadastra endereço (auth) |
| POST | `/orders` | Cria pedido (auth) |
| GET | `/zipcode/{cep}` | Busca CEP |

Todos os endpoints autenticados requerem header: `Authorization: Bearer <token>`

---

## Links úteis

- [Documentação da API](https://nucleodeai.docs.apiary.io/#reference)
- [Protótipo visual](https://leaves-sky-97878184.figma.site/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Koin Annotations](https://insert-koin.io/docs/reference/koin-annotations/start)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
