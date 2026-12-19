# Guia do Usuário — Assistente Pessoal

Este guia é para quem deseja **apenas baixar e usar** o Assistente Pessoal no Windows, sem precisar mexer com código ou
programação.

---

## 1. Instale o Ollama (o "cérebro" da IA)

O Agente Coordenador usa o **Ollama** para responder em linguagem natural diretamente no seu computador (sem precisar
pagar APIs externas).

1. Acesse [ollama.com/download](https://ollama.com/download) e baixe o instalador para Windows.
2. Execute o instalador e conclua a instalação normalmente.
3. Abra o **Prompt de Comando** ou **PowerShell** e execute o comando abaixo **uma única vez** para baixar o modelo de
   IA:

```powershell
ollama pull llama3:latest
```

> **Dica:** Após concluir o download, você pode fechar o terminal. O Ollama continua rodando em segundo plano (ícone
> próximo ao relógio do Windows).

---

## 2. Baixe e extraia o Assistente Pessoal

1. Vá até a aba **Releases** na página principal deste projeto no GitHub.
2. Baixe o arquivo `.zip` mais recente (por exemplo, `PersonalAssistant-v1.0.0-windows.zip`).
3. Extraia o conteúdo para uma pasta fácil de encontrar, como `C:\PersonalAssistant`.

---

## 3. Como executar

1. Dentro da pasta extraída, dê um duplo clique em **`PersonalAssistant.exe`**.
2. Abra o seu navegador e acesse:

```text
http://localhost:8080
```

> **Primeira utilização:** O aplicativo já começa com categorias padrão criadas automaticamente (`Geral`, `Trabalho`,
> `Estudos`, `Pessoal` e `Saúde`). Você também pode digitar qualquer nome novo no campo de categoria para criá-la na hora.

---

## 4. Exemplos do que você pode pedir ao Agente

Na barra lateral direita (**Agente Coordenador**), experimente digitar:

- *"Agenda revisão do projeto hoje das 19:00 às 19:45"*
- *"Registra um gasto variável de R$ 38,50 com almoço hoje"*
- *"Quais tarefas tenho pendentes hoje?"*
- *"Como está meu orçamento e meus gastos deste mês?"*

---

## 5. Perguntas Rápidas (Troubleshooting)

- **O Agente Coordenador não responde:** Verifique se o ícone do **Ollama** está ativo na bandeja do sistema (próximo ao
  relógio). Se não estiver, abra o menu Iniciar e inicie o aplicativo **Ollama**.
- **Como fechar o Assistente Pessoal:** Feche o processo pelo ícone na bandeja do sistema ou pelo **Gerenciador de
  Tarefas** (`PersonalAssistant`).
- **Preciso de internet para usar?** Apenas para baixar o aplicativo e o modelo do Ollama na primeira vez. Depois disso,
  o uso é totalmente local.