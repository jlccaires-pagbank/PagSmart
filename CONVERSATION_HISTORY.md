# Histórico de Desenvolvimento — PagSmart

Resumo detalhado de toda a conversa de desenvolvimento do app PagSmart, para referência futura de humanos e agentes de IA.

---

## Contexto Inicial

**Objetivo:** Desenvolver um app Android nativo (Kotlin/Jetpack Compose) de venda de maquininhas de cartão, estilo PagBank.

**Insumos fornecidos:**
- Protótipo visual (imagem PNG com telas)
- Especificações de layout em 2 documentos MD (LAYOUT_SPECS_ANDROID_IOS.md e LAYOUT_SPECS_JETPACK_SWIFTUI.md)
- Fluxo de navegação e estados (NAVIGATION_FLOW.md)
- Contrato da API em formato API Blueprint (nucleodeai.apib)
- Links para documentação da API e Figma

**Estado inicial do projeto:** Template Android vazio com Jetpack Compose configurado (AGP 9.2.1, Kotlin 2.2.10, Compose BOM 2026.02.01).

---

## Etapa 1 — Implementação Base Completa

### Ações realizadas:
1. **Dependências adicionadas** ao `libs.versions.toml` e `build.gradle.kts`:
   - Navigation Compose, ViewModel Compose
   - Retrofit + OkHttp + Gson Converter
   - Coil (carregamento de imagens)
   - Material Icons Extended

2. **Tema customizado** (Color.kt, Theme.kt, Type.kt) com cores PagBank

3. **Camada de dados:**
   - `Models.kt` — data classes para API (auth, machines, addresses, orders, checkout state)
   - `ApiService.kt` — interface Retrofit com todos os endpoints
   - `RetrofitClient.kt` — singleton com OkHttp + logging
   - `PagSmartRepository.kt` — repository com chamadas à API
   - `SessionManager.kt` — singleton para token/user

4. **Telas implementadas** (7 telas com ViewModels):
   - `LoginScreen` — validação de email/senha, gradiente verde, card central
   - `HomeScreen` — Bottom tabs (Maquininhas + Perfil), header verde
   - `MachinesListScreen` — cards de produto com imagem, preço, features, badge de taxa
   - `ProfileScreen` — header com avatar, dados do usuário, menu, logout com dialog
   - `ProductConfirmationScreen` — produto, quantidade (+/-), pagamento (crédito/PIX), resumo
   - `DeliveryAddressScreen` — lista de endereços, seleção, formulário novo endereço, busca CEP
   - `ConclusionScreen` — animação de sucesso, número do pedido, resumo completo

5. **Navegação:** `NavGraph.kt` com Compose Navigation e rotas tipadas

6. **AndroidManifest:** permissão INTERNET adicionada

### Resultado: BUILD SUCCESSFUL ✅

---

## Etapa 2 — Correção de URL Base

**Solicitação:** Alterar URL base para `https://private-anon-pagbank.apiary-mock.com/`

**Resultado:** A URL já estava correta. Nenhuma alteração necessária.

---

## Etapa 3 — Correção de Margens e System Bar

**Problema:** A status bar (relógio) ficava sobrepondo o conteúdo em várias telas.

**Solução:**
- Adicionado `safeDrawingPadding()` no `Surface` da `MainActivity` — resolve para TODAS as telas de uma vez
- Removido o card global da `ConclusionScreen` — layout agora usa `Column` com seções independentes

---

## Etapa 4 — Injeção de Dependências com Koin Annotations

**Solicitação:** Usar Koin com annotations para DI.

**Desafios enfrentados:**
- AGP 9.x com built-in Kotlin bloqueia KSP de adicionar sourceSets via `kotlin.sourceSets`
- Solução: propriedade `android.disallowKotlinSourceSets=false` em `gradle.properties`
- Plugin `kotlin-android` externo incompatível com AGP 9 built-in Kotlin

**Implementação final:**
- KSP 2.3.2 + Koin Annotations 2.3.1 + Koin 4.2.0
- `NetworkModule` com `@Module` e `@Single` para OkHttp/Retrofit/ApiService
- `PagSmartRepository` com `@Single`
- ViewModels com `@KoinViewModel`
- `AppModule` com `@ComponentScan` + `includes = [NetworkModule::class]`
- `PagSmartApplication` inicializa Koin com `AppModule().module`
- Telas usam `koinViewModel()` ao invés de `viewModel()`

### Resultado: BUILD SUCCESSFUL ✅

---

## Etapa 5 — Testes Unitários e de UI

**Implementação:**

### Testes unitários (`app/src/test/.../unit/`):
- `CheckoutViewModelTest` — 10 testes (cálculos, quantidade, pagamento)
- `SessionManagerTest` — 4 testes
- `PagSmartRepositoryTest` — 6 testes (verifica Bearer prefix, chamadas API)
- `MachinesViewModelTest` — 3 testes (sucesso, falha, fallback)
- `ProfileViewModelTest` — 6 testes
- `DeliveryViewModelTest` — 6 testes
- `MainDispatcherRule` — helper para testes com coroutines

### Testes de UI (`app/src/androidTest/.../ui/`):
- `LoginScreenTest` — 7 testes (renderização, validação)
- `HomeScreenTest` — 4 testes (tabs, navegação)
- `ProductConfirmationScreenTest` — 4 testes

**Dependências adicionadas:** MockK, Coroutines Test, Turbine, Arch Core Testing, Koin Test

---

## Etapa 6 — Sealed Class para PaymentMethod

**Solicitação:** Substituir `String` ("credit"/"pix") por sealed class.

**Implementação:**
```kotlin
sealed class PaymentMethod(val apiValue: String) {
    object Credit : PaymentMethod("credit")
    object Pix : PaymentMethod("pix")
}
```

**Arquivos alterados:** Models.kt, CheckoutViewModel, ConclusionViewModel, ProductConfirmationScreen, ConclusionScreen, CheckoutViewModelTest.

---

## Etapa 7 — Erro Koin nos Testes de UI

**Problema:** `NoDefinitionFoundException: No definition found for type 'ApiService'` nos testes instrumentados.

**Causa:** A `PagSmartApplication` iniciava Koin com o módulo real antes dos testes configurarem seus módulos de teste.

**Solução:**
- Criado `TestApplication` (sem Koin) e `TestRunner` customizado
- Testes usam `startKoin { modules(testModule) }` com implementações fake de `ApiService`
- `stopKoin()` no `@Before` para limpar instâncias residuais

---

## Etapa 8 — SessionManager via DI

**Solicitação:** `SessionManager` não estava sendo gerenciado pelo DI.

**Mudança:** Convertido de `object` para `class` com `@Single`. Injetado via construtor em todos os ViewModels que o usam:
- `LoginViewModel(repository, sessionManager)`
- `ProfileViewModel(repository, sessionManager)`
- `DeliveryViewModel(repository, sessionManager)`
- `ConclusionViewModel(repository, sessionManager)`

---

## Etapa 9 — Erro Koin ao Rodar o App (NetworkModule)

**Problema:** `NoDefinitionFoundException: No definition found for type 'ApiService'`

**Causa:** `@ComponentScan` não detecta automaticamente módulos com `@Module` que fornecem definições via métodos.

**Solução:** `@Module(includes = [NetworkModule::class])` no `AppModule`.

---

## Etapa 10 — Análise de Código (Segurança/Arquitetura/Boas Práticas)

**16 pontos identificados**, dos quais 12 foram selecionados para implementação.

---

## Etapa 11 — Refatoração Completa (12 itens)

### Item 2 — Login mock removido
O catch que criava token/user fake foi eliminado. Agora retorna `Result.Error` em falha.

### Item 6 — Repository com interface
- Criada `domain.repository.PagSmartRepository` (interface)
- `data.repository.PagSmartRepositoryImpl` com `@Single(binds = [...])`

### Item 7 — ViewModels independentes
`ConclusionViewModel.placeOrder()` recebe `CheckoutState` (dados puros) ao invés de outro ViewModel.

### Item 8 — Use Cases criados
7 Use Cases na camada domain, anotados com `@Factory`:
- LoginUseCase, GetMachinesUseCase, GetProfileUseCase
- GetAddressesUseCase, AddAddressUseCase, PlaceOrderUseCase, LookupZipCodeUseCase

### Item 9 — Separação DTOs vs Domain models
- `data.model` → DTOs com `@SerializedName` (formato JSON)
- `domain.model` → Entidades puras Kotlin
- `data.mapper` → Funções de extensão para conversão

### Item 10 — ViewModels scoped corretamente
`checkoutViewModel` e `machinesViewModel` scoped ao `LocalViewModelStoreOwner` (Activity).

### Item 11 — Strings externalizadas
`strings.xml` completo com ~60 strings cobrindo todas as telas.

### Item 12 — Cores inline removidas
Adicionadas `InfoBlueDark`, `GradientGreenLight`, `GradientBlueLight` ao tema.

### Item 13 — Formatação de moeda
`CurrencyFormat.kt` com `Double.toBrazilianCurrency()` usando `NumberFormat` + Locale BR.

### Item 14 — Result wrapper
`Result<T>` sealed class com `Success`/`Error` + `safeApiCall` no repository.

### Item 15 — `!!` removidos
Repository usa safe calls, smart cast e early returns.

### Item 18 — Import não utilizado
Removido `SerializedName` sem uso. No novo código, todos os `@SerializedName` são usados nos DTOs.

---

## Etapa 12 — README.md

Criado documento completo para onboarding de desenvolvedores com:
- Pré-requisitos e setup
- Diagrama de arquitetura
- Estrutura de pastas explicada
- Design System (cores, tipografia, espaçamentos)
- Como funciona o Koin
- Detalhes de cada camada
- Padrões de teste
- Convenções de código
- Endpoints da API

---

## Estado Final do Projeto

### Arquitetura
```
Clean Architecture: UI → Domain ← Data
```

### Stack tecnológica
| Componente | Tecnologia |
|-----------|-----------|
| UI | Jetpack Compose + Material3 |
| Navegação | Compose Navigation |
| DI | Koin 4.2 + Annotations (KSP) |
| HTTP | Retrofit 2.11 + OkHttp 4.12 |
| Imagens | Coil 2.7 |
| State | StateFlow + ViewModel |
| Testes | JUnit4 + MockK + Coroutines Test + Compose UI Test |

### Métricas
- ~25 arquivos fonte Kotlin
- 7 telas composable
- 7 ViewModels
- 7 Use Cases
- ~35 testes (unitários + UI)
- 1 módulo Gradle

### Problemas conhecidos/pendentes
- Logging HTTP ativo em release (deveria ser condicional via `BuildConfig.DEBUG`)
- Base URL hardcoded (deveria ser `buildConfigField`)
- `allowBackup="true"` no Manifest
- ProGuard/R8 não configurado para release
- Token não persiste entre sessões (apenas em memória)
- Testes de UI dependem de Koin test module manual (não usa TestRunner customizado no build.gradle)

---

## Cronologia resumida

| # | Solicitação | Tipo |
|---|------------|------|
| 1 | Desenvolver app completo | Feature |
| 2 | Alterar URL base | Config |
| 3 | Corrigir margens/system bar | Bug fix |
| 4 | Integrar Koin com annotations | Refactor |
| 5 | Escrever testes | Test |
| 6 | PaymentMethod como sealed class | Refactor |
| 7 | Fix erro Koin nos testes UI | Bug fix |
| 8 | SessionManager via DI | Refactor |
| 9 | Fix erro Koin no app (NetworkModule) | Bug fix |
| 10 | Análise de código | Review |
| 11 | Refatoração (12 itens) | Refactor |
| 12 | README.md | Docs |
| 13 | Este resumo | Docs |
