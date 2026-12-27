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
- Relatório mensal em Excel e PDF, por naipe (Sopranos, Contraltos, Tenores, Baixos) e em ordem alfabética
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

## Roadmap

- [x] Estrutura do projeto
- [x] Configuração do Firebase
- [ ] Login
- [ ] Camada de dados no Firestore
- [ ] Calendário mensal
- [ ] Detalhes e edição de eventos
- [ ] Tela de presença
- [ ] Cadastro de integrantes
- [ ] Relatório em Excel e PDF
- [ ] Mensagens para o WhatsApp
- [ ] Lembretes e extras

## Autor

Eliezer — estudante de Sistemas de Informação na Universidade Federal de Uberlândia (UFU).
