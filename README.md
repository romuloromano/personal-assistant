[🇺🇸 Read this in English](README.en.md)

# Assistente Pessoal (Rotina & Finanças)

Aplicação desktop/web local para gerenciamento de rotina diária, finanças pessoais e orquestração por Inteligência
Artificial via **Ollama**. Tudo roda localmente na sua máquina, mantendo seus dados e conversas sob seu controle.

## Funcionalidades

- **Painel de Tarefas:** Agendamento com categoria e cor automática (criação livre ou por sugestão), controle de
  conclusão e filtro histórico por **dia** (`dd/MM/yyyy`) ou **mês inteiro** (`MM/yyyy`).
- **Painel de Finanças:** Orçamento mensal, lançamentos (Gasto Fixo, Variável e Ganho Extra), resumo de saldo em tempo
  real, exclusão de registros e filtro histórico por **mês/ano** (`MM/yyyy`).
- **Agente Coordenador (IA Local):** Converse em linguagem natural via **Ollama** para agendar tarefas, consultar
  pendências e registrar ou analisar gastos.

## Como começar (escolha o seu perfil)

| Perfil                           | O que você precisa                                                                      | Guia                                                |
|:---------------------------------|:----------------------------------------------------------------------------------------|:----------------------------------------------------|
| **Usuário Comum**                | Apenas baixar o executável pronto (`.zip`), configurar o Ollama e usar no dia a dia.    | [Guia do Usuário](docs/GUIA_USUARIO.md)             |
| **Desenvolvedor / Contribuidor** | Baixar o código-fonte, rodar em modo dev, compilar e gerar o executável com `jpackage`. | [Guia do Desenvolvedor](docs/GUIA_DESENVOLVEDOR.md) |

## Download do Executável (Windows)

Se você não quer compilar o código, acesse a aba **[Releases](../../releases)** deste repositório, baixe o arquivo
`.zip` mais recente (ex.: `PersonalAssistant-v1.0.0-windows.zip`) e siga o [Guia do Usuário](docs/GUIA_USUARIO.md).

## Licença

Este projeto é distribuído de forma aberta para fins de estudo, uso pessoal e colaboração.