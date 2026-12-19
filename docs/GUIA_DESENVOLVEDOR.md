# Guia do Desenvolvedor — Assistente Pessoal

Este guia reúne as informações técnicas para executar o projeto em modo de desenvolvimento, compilar o `.jar` e gerar o
executável Windows com `jpackage`.

---

## Tecnologias Utilizadas

- **Backend:** Java 21, Quarkus, Hibernate ORM com Panache
- **Frontend:** Qute Templates, HTMX 2.0, Tailwind CSS
- **IA Local:** Ollama (`llama3:latest` por padrão)
- **Build & Packaging:** Maven + `jpackage` (Windows App Image)

## Pré-requisitos

- **Java 21** (JDK completo com `jpackage`)
- **Maven**
- **Ollama** instalado e em execução localmente
- **PowerShell** (Windows) para utilizar o script `build.ps1`

## Estrutura do Projeto

```text
src/main/java/br/com/assistant/
└── domain/
    ├── application/service/     # Regras de negócio (TaskService, FinanceService)
    ├── infrastructure/
    │   ├── ai/                  # Integração com o Agente Coordenador (Ollama)
    │   └── persistence/         # Entidades Panache, repositórios e CategorySeeder
    ├── model/                   # Modelos de domínio
    ├── repository/              # Interfaces de repositório
    └── web/                     # Recursos REST / Qute (DashboardResource)

src/main/resources/templates/
├── index.html                   # Layout principal e abas
└── fragments/
    ├── tasks-panel.html         # Painel de tarefas e filtros históricos
    ├── task-list.html           # Lista reutilizável de tarefas
    └── finance-panel.html       # Painel de finanças e filtros históricos
```

## Executando em Modo Desenvolvimento

Para rodar com *live reload* sem precisar empacotar o executável a cada alteração:

```powershell
mvn quarkus:dev
```

A aplicação ficará disponível em `http://localhost:8080`.

## Build e Empacotamento (Windows)

### Opção 1: Script automatizado (Recomendado)

Na raiz do projeto, execute:

```powershell
.\build.ps1
```

O script encerra automaticamente instâncias abertas do `PersonalAssistant`, roda o Maven, copia o `.jar` para
`target\dist-input\app.jar`, remove a pasta `dist` anterior e gera o novo executável em
`dist\PersonalAssistant\PersonalAssistant.exe`.

> Caso o PowerShell bloqueie a execução de scripts, utilize:
> ```powershell
> powershell -ExecutionPolicy Bypass -File .\build.ps1
> ```

### Opção 2: Passo a passo manual

**1. Gerar o `.jar` e preparar o empacotamento:**

```powershell
mvn clean package -DskipTests

New-Item -ItemType Directory -Force -Path target\dist-input
Copy-Item target\*-runner.jar target\dist-input\app.jar -Force
```

**2. Gerar o executável com `jpackage` (primeira execução):**

```powershell
jpackage `
  --type app-image `
  --name "PersonalAssistant" `
  --input target\dist-input `
  --main-jar app.jar `
  --dest dist
```

**3. Recompilação / Atualização (quando `dist\PersonalAssistant` já existe):**

O `jpackage` não sobrescreve o diretório de destino por segurança. Após alterar o código ou templates e repetir o passo
1, encerre o processo (se estiver aberto), remova a pasta `dist` antiga e execute o `jpackage` novamente:

```powershell
Stop-Process -Name "PersonalAssistant" -Force -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force dist -ErrorAction SilentlyContinue

jpackage `
  --type app-image `
  --name "PersonalAssistant" `
  --input target\dist-input `
  --main-jar app.jar `
  --dest dist
```

> **Dica:** Se o `Remove-Item` informar que algum arquivo está em uso, feche o aplicativo pela bandeja do sistema
> (próximo ao relógio) e rode o bloco novamente.

## Como Contribuir

1. Faça um **fork** deste repositório.
2. Crie uma branch para sua melhoria ou correção (`git checkout -b feat/minha-melhoria`).
3. Faça suas alterações e valide o build com `mvn clean package -DskipTests`.
4. Abra um **Pull Request** descrevendo claramente o que foi alterado.

## Publicando uma Nova Release (Mantenedores)

1. Execute `.\build.ps1` para gerar a versão mais recente em `dist\PersonalAssistant`.
2. Compacte a pasta `dist\PersonalAssistant` em um arquivo `.zip` (ex.: `PersonalAssistant-v1.0.0-windows.zip`).
3. No GitHub, acesse **Releases → Draft a new release**, informe a tag da versão e anexe o `.zip`.