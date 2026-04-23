# Android Clean Arch Generator — Plugin

Plugin para Android Studio que gera boilerplate de Clean Architecture com Koin e Jetpack Compose.

## Como usar

1. Clique com botão direito em qualquer pasta do projeto
2. Vá em **New → Clean Arch Feature...**
3. Digite o nome da feature (ex: `Login`, `Home`, `UserProfile`)
4. Escolha o modo de geração:
   - **Presentation only** → ViewModel + UiState + Screen
   - **Full Clean Arch** → + UseCase + Repository (interface + impl) + Koin Module
5. Clique OK

---

## Estrutura gerada (Full Clean Arch)

```
SuaPasta/
├── presentation/
│   ├── LoginViewModel.kt
│   ├── LoginUiState.kt
│   └── LoginScreen.kt
├── domain/
│   ├── usecase/
│   │   └── LoginUseCase.kt
│   └── repository/
│       └── LoginRepository.kt       ← interface
├── data/
│   └── repository/
│       └── LoginRepositoryImpl.kt   ← implementação
└── di/
    └── LoginModule.kt               ← módulo Koin
```

---

## Como rodar localmente

### Pré-requisitos
- IntelliJ IDEA Community (não Android Studio)
- JDK 17+
- Android Studio instalado na máquina (o Gradle vai achar automaticamente)

### Rodando
```bash
./gradlew runIde
```

Isso abre uma instância sandbox do Android Studio com o plugin instalado.

### Buildando o .zip para distribuição
```bash
./gradlew buildPlugin
```

O arquivo ficará em `build/distributions/`.

---

## Publicando no JetBrains Marketplace

1. Crie uma conta em https://plugins.jetbrains.com
2. Configure as variáveis de ambiente:
   ```
   PUBLISH_TOKEN=seu_token_aqui
   ```
3. Execute:
   ```bash
   ./gradlew publishPlugin
   ```

---

## Stack gerada pelo plugin

- **Kotlin** + **Jetpack Compose**
- **Koin** para injeção de dependências
- **ViewModel** + **StateFlow** + **UiState**
- **Clean Architecture** por camadas (data / domain / presentation)
