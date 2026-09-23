# Presença Coral

Aplicativo Android para registro de presença nos ensaios de um coral, substituindo o caderno de assinaturas.

> **Status:** em desenvolvimento

## O problema

Em cada ensaio, os integrantes assinavam um caderno. No fim do mês, alguém precisava contar as presenças à mão, naipe por naipe. Além disso, a agenda de ensaios muda de semana para semana: um naipe pode ser remanejado para outro dia, e há ensaios gerais com todos os naipes juntos.

## Como funciona

1. O tablet fica disponível no ensaio.
2. O app reconhece a data do dia automaticamente e mostra apenas os naipes que ensaiam naquele dia.
3. O integrante escolhe o seu naipe (Sopranos, Contraltos, Tenores ou Baixos), toca no próprio nome e confirma a presença.
4. O coordenador, em uma área protegida por PIN, define a cada semana quais naipes ensaiam em cada dia.
5. No fim do mês, o app exporta uma planilha Excel (`.xlsx`) editável com:
   - uma aba **Geral**, com todos os integrantes nas linhas e cada data de ensaio do mês nas colunas;
   - uma aba **por naipe**, com as datas exatas em que aquele naipe ensaiou.

Legenda da planilha: **P** = presente · **F** = falta · **–** = não havia ensaio do naipe naquele dia.

## Decisões de projeto

- **100% offline:** os dados ficam em um banco SQLite local no próprio tablet. Não há servidor, nuvem nem custo mensal.
- **Sem permissão de internet:** o app não solicita acesso à rede, portanto não consegue enviar dados dos integrantes para fora do dispositivo.
- **Agenda flexível:** os naipes são associados a cada data de ensaio, e não a um dia fixo da semana.
- **Faltas calculadas, não gravadas:** uma falta é inferida quando havia ensaio do naipe na data e não existe presença registrada.

## Tecnologias

- Kotlin
- Jetpack Compose (interface)
- Room + KSP (camada de persistência sobre SQLite)
- Geração de planilhas `.xlsx`

## Modelo de dados

| Tabela | Descrição |
|---|---|
| `integrante` | Nome, naipe e se está ativo no coral |
| `ensaio` | Data do ensaio e se é ensaio geral |
| `ensaio_naipe` | Quais naipes ensaiam em cada data |
| `presenca` | Qual integrante esteve presente em qual data |

## Roadmap

- [x] Estrutura do projeto e modelo de dados
- [ ] Banco de dados (DAOs e configuração do Room)
- [ ] Tela de presença: naipe → nome → confirmação
- [ ] Área do coordenador: cadastro de integrantes e agenda semanal
- [ ] Exportação mensal para Excel
- [ ] Backup e restauração do banco

## Autor

Eliezer — estudante de Sistemas de Informação na Universidade Federal de Uberlândia (UFU).
