# Presença Coral

Aplicativo Android para o regente e os bolsistas de um coral organizarem a agenda de ensaios e apresentações, registrarem a presença dos coralistas e gerarem o relatório mensal.

> **Status:** em desenvolvimento

## O problema

A presença era registrada em um caderno e, no fim do mês, alguém precisava contar tudo à mão, naipe por naipe. A agenda também muda com frequência: há uma semana base de ensaios, mas semanas com apresentação reorganizam os dias, juntam naipes ou viram folga.

## Funcionalidades

**Agenda**
- Calendário mensal com cores por tipo de evento (ensaio de naipe, ensaio geral, apresentação, sem ensaio)
- Semana base: vozes agudas na segunda e na quarta, vozes graves na terça e na quinta, ensaio geral na sexta, das 19h às 21h
- Exceções por dia: trocar naipes, marcar ensaio geral, apresentação, recesso, feriado ou folga
- Mais de um evento no mesmo dia e ensaios extras no fim de semana
- Modelos de semana, cópia da semana anterior e feriados nacionais automáticos

**Apresentações**
- Local com link do Google Maps, roupa, repertório e horários (chegada, montagem, ensaio, início)
- Checklist de equipamento e biblioteca de repertório

**Presença**
- Marcação de presença por evento, com falta justificada
- Frequência por integrante e alerta de faltas seguidas

**Relatórios e comunicação**
- Relatório mensal em Excel e PDF no mesmo modelo da planilha de frequência do coral (naipes B, C, S, T e ordem alfabética)
- Mensagens prontas para o grupo do WhatsApp (apresentação e agenda da semana)
- Lembretes antes das apresentações

## Decisões de projeto

- **Sincronização entre aparelhos:** os dados ficam no Cloud Firestore, então regente e bolsistas veem as mesmas informações.
- **Funciona sem internet:** o Firestore mantém uma cópia local e envia as alterações quando a conexão volta.
- **Acesso restrito:** só contas criadas pelo administrador entram no app, e as regras do banco exigem login.
- **Semana base + exceções:** o banco guarda apenas a semana padrão e os dias alterados, e não cada dia do ano.
- **Faltas calculadas, não gravadas:** uma falta é inferida quando o naipe foi convocado e não existe presença registrada.
- **Dados mínimos:** dos coralistas, só nome e naipe.

## Tecnologias

- Kotlin
- Jetpack Compose (interface)
- Firebase Authentication e Cloud Firestore
- Geração de planilhas `.xlsx` e PDF

## Como rodar

O arquivo `app/google-services.json` não está no repositório. Para rodar, crie um projeto no Firebase, registre um app Android com o pacote `com.eliezer.presencacoral` e coloque o arquivo baixado na pasta `app`.

## Como publicar uma atualização

1. Aumente o `versionCode` (e o `versionName`) em `app/build.gradle.kts`.
2. Gere o APK em **Build → Generate Signed App Bundle or APK → APK**, com a chave do projeto.
3. Envie o APK para um lugar com link (por exemplo, o Google Drive).
4. No console do Firebase, em **Firestore → configuracoes → app**, atualize os campos `versao` (número igual ao novo `versionCode`) e `link`.
5. Quem estiver com a versão antiga verá o aviso **"Há uma nova versão do app"** no calendário.

## Roadmap

- [x] Estrutura do projeto
- [x] Configuração do Firebase
- [x] Login
- [x] Camada de dados no Firestore
- [x] Cadastro de integrantes e importação da planilha
- [x] Calendário mensal com semana base, feriados e exceções
- [x] Detalhes e edição de ensaios e apresentações
- [x] Tela de presença
- [x] Relatório mensal em Excel e PDF no modelo da planilha do coral
- [x] Mensagens para o WhatsApp (evento e agenda da semana)
- [x] Período de ensaios, recessos, horário e local configuráveis pelo app
- [x] Copiar as alterações da semana anterior
- [x] Aviso de nova versão do app
- [ ] Modelos de semana
- [ ] Lembretes antes das apresentações
- [ ] Checklist de equipamento e biblioteca de repertório

## Autor

Eliezer — estudante de Sistemas de Informação na Universidade Federal de Uberlândia (UFU).
