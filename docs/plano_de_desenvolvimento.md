# UFPI Connect — plano de desenvolvimento

O primeiro marco é demonstrar um aviso publicado por um responsável e consultado por um estudante no celular. A consulta manual servirá de base para a seleção automática por proximidade e para a comparação entre os dois modos no TCC.

Use o [guia do repositório](../CLAUDE.md) para comandos e convenções, a [documentação técnica](documentacao_tcc_smart_campus.md) para o modelo de domínio e a [proposta de TCC I](Proposta_TCC_UFPI_Connect.pdf) para o protocolo experimental. A regra temporal está na seção 7.2 da proposta e os critérios de comparação na seção 8. O k-NN entra como candidato na pesquisa da etapa 5. Sua adoção no aplicativo dependerá da validação.

## 1. Banco de dados e consulta pública por zona

Validar a conexão do Spring Boot com o PostgreSQL do Docker Compose. Versionar o esquema de locais, beacons, conteúdos e vínculos entre conteúdo e local. Cada beacon pertence a um local. Uma publicação pode atender vários locais. Implementar a consulta por local sob o prefixo existente da API, com filtros de visibilidade pública, estado publicado e vigência. Usar a mesma referência de tempo para toda a consulta, com início inclusivo e fim exclusivo.

**Aceite.** Em duas salas com publicações de teste, conferir um aviso exclusivo e outro compartilhado. Verificar os instantes de início e fim, avisos futuros, vencidos, retirados e restritos. Uma sala cadastrada sem avisos vigentes retorna uma lista vazia. Registrar um exemplo de chamada e da resposta.

## 2. Publicação administrativa e consulta manual

No painel Next.js, permitir que o responsável autenticado publique, edite e retire avisos. A API verifica sua permissão sobre todos os locais associados. No Flutter, permitir a escolha de bloco e sala e o acesso às publicações pelo serviço da etapa 1.

**Aceite.** Publicar um aviso no painel, encontrá-lo no celular e verificar sua retirada na consulta seguinte. Testar a tentativa de editar uma sala fora da área do responsável e distinguir sala sem aviso de falha de rede.

## 3. Firmware ESP32 e leitura BLE no Android

Transmitir um identificador lógico estável por placa, com potência e intervalo de anúncio configuráveis. No aplicativo aberto, detectar os anúncios, reconhecer os identificadores cadastrados e registrar instante e RSSI durante as sessões experimentais. Começar em bancada com uma placa e um Android físico e depois avançar para as três zonas. A bancada pode começar em paralelo à etapa 2.

**Aceite.** Obter em aparelho físico um registro que possa ser reproduzido nos testes. Com Bluetooth desligado ou permissão negada, a consulta manual continua acessível. O processamento dos sinais ocorre no aparelho.

## 4. Decisão de zona e transição entre salas

Implementar a regra da seção 7.2 em um componente que aceite leituras gravadas ou ao vivo. Exigir K janelas consecutivas para confirmar a zona. Na primeira janela de dúvida, suspender o aviso. Medir H desde a última evidência válida. Uma vitória isolada durante a transição não renova H. Se confirmação e expiração coincidirem, a confirmação prevalece. Ao escolher o modo manual, invalidar a decisão automática e as consultas pendentes.

**Aceite.** Reproduzir chegada, permanência na soleira, retorno à origem, entrada no corredor, perda total de sinal e confirmação antes, no instante e depois de H. Conferir o conteúdo visível em cada caso, inclusive quando a resposta da sala anterior chega atrasada.

## 5. Comparação dos algoritmos

Executar máximo por janela, máximo com margem e histerese e k-NN por assinatura de sinais sobre os mesmos percursos. Separar treino, validação e teste por sessões completas. Medir erros por zona, cobertura, rejeições, trocas indevidas, atraso de transição e custo de calibração. Aplicar à configuração integrada a política de exibição da etapa 4.

**Aceite.** Reproduzir a comparação a partir dos registros. Escolher o método e congelar os parâmetros na validação antes de usar o conjunto de teste reservado.

## 6. Validação técnica no campus

Instalar o piloto em duas salas e um corredor. Registrar a referência física independentemente do rádio. Repetir ensaios no centro, na soleira e fora da área, variando posição do corpo e abertura da porta. Verificar também perda de rede, vigência dos avisos e acessibilidade da consulta manual.

**Aceite.** Para cada percurso, confrontar a posição observada, a decisão de zona e o aviso exibido. Contabilizar também as tentativas inconclusivas, as travessias sem confirmação e o tempo de exposição ao aviso na fronteira.

## 7. Avaliação com estudantes e entrega

Conforme aprovação institucional e recrutamento, comparar tarefas equivalentes em consulta manual e automática, alternando a ordem dos modos. Registrar tempo, sucesso, desistências e correções manuais. Consolidar a versão avaliada, a configuração do piloto, os passos de reprodução e os resultados para a monografia.

**Aceite.** Identificar a versão que produziu os resultados e reproduzir a análise. Se a etapa com estudantes ficar pendente, apresentar as conclusões sustentadas pelos ensaios técnicos e registrar essa limitação.
