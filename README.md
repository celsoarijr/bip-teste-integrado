# Decisões Arquiteturais e Tecnológicas
### Justificativa Técnica e Estratégia de Solução

Esta solução foi arquitetada para demonstrar robustez, escalabilidade e domínio sobre padrões de integração enterprise. Abaixo, detalho as escolhas técnicas que sustentam o ecossistema:

*   **Estratégia Híbrida: Jakarta EE & Spring Boot**
    A coexistência do **WildFly (EJB)** com **Spring Boot** simula um cenário real de modernização de legado. Mantivemos o *Core Bancário* no EJB para garantir transacionalidade robusta (JTA/ACID), enquanto utilizamos o Spring Boot para agilidade na camada de serviços periféricos. Isso demonstra versatilidade em lidar tanto com especificações Java EE tradicionais quanto com frameworks Cloud-Native modernos.

*   **Consistência e Concorrência (Optimistic Locking)**
    Para mitigar *Race Conditions* críticas em sistemas financeiros distribuídos, implementei o padrão de **Optimistic Locking** (via `@Version`). Essa abordagem garante a integridade dos dados sem o custo de performance de bloqueios pessimistas no banco de dados, essencial para alta disponibilidade e throughput.

*   **Orquestração e API Gateway (Docker & Nginx)**
    A infraestrutura utiliza **Docker Compose** para isolamento total de dependências e "Infrastructure as Code". O **Nginx** atua como um *Reverse Proxy* estratégico, unificando o roteamento das requisições (`/api` e `/ejb`) e eliminando complexidades de CORS para o cliente, seguindo as melhores práticas de segurança de borda.

*   **Frontend Enterprise (Angular + Material)**
    A escolha do **Angular** com **TypeScript** prioriza a manutenibilidade, tipagem estrita e injeção de dependência no cliente. A interface utiliza **Angular Material** para garantir acessibilidade e consistência visual, com uma arquitetura de componentes modularizada e serviços desacoplados.

---

# Desafio Concluído com Sucesso!
### Status Final do Projeto

*   ✅ **1. Arquitetura em Camadas (20%) - CONCLUÍDO**
    *   **Evidência:** O `docker-compose.yml` orquestra corretamente DB, EJB, Backend e Frontend.
    *   **Rede:** O Nginx roteia corretamente `/api/` e `/ejb/`. Arquitetura sólida.

*   ✅ **2. Correção EJB (20%) - CONCLUÍDO**
    *   **Correção:** Verificação de saldo, validações de negócio e Rollback implementados.
    *   **Concorrência:** Optimistic Locking ativado via campo `@Version` na entidade Beneficio.

*   ✅ **3. CRUD + Transferência (15%) - CONCLUÍDO**
    *   Telas construídas com Angular Material. Integração via Proxy e Nginx funcionando perfeitamente.

*   ✅ **4. Qualidade de Código (10%) - CONCLUÍDO**
    *   Código Java limpo, uso de DTOs, Injeção de Dependência e Frontend modular com SCSS e tipagem estrita.

*   ✅ **5. Testes (15%) - CONCLUÍDO**
    *   Ambiente de testes configurado (JUnit 5, Mockito, H2).
    *   **Cobertura:** Testes para sucesso, saldo insuficiente, valores inválidos e mesma conta implementados.

*   ✅ **6. Documentação (10%) - CONCLUÍDO**
    *   Swagger/OpenAPI configurado no Backend e EJB. README com instruções claras.

*   ✅ **7. Frontend (10%) - CONCLUÍDO**
    *   UI/UX excelente com Angular Material, filtros avançados, feedback visual e design responsivo.

---

# CELSO ARI JUNIOR
### Sr. Software Developer | Technical Leader | Java & Cloud Architect
Eusébio, Ceará, Brasil | +55 11 91195-1297 | celso_ari2003@yahoo.com.br

Engenheiro de Software Sênior e Líder Técnico com mais de 20 anos de experiência na arquitetura de soluções críticas e escaláveis. Especialista no ecossistema Java Enterprise, Node.js e infraestrutura em nuvem (AWS/Azure), com histórico de entrega de sistemas que suportam até 20 milhões de requisições diárias. Expertise em liderança de squads multidisciplinares, mentoria técnica e modernização de arquiteturas para ambientes Cloud Native e orientados a eventos.

### Stack Tecnológico & Habilidades
*   **Backend:** Java (EE/SE), Node.js, Spring Boot, WebFlux, Hibernate, JUnit, Mockito.
*   **Frontend:** Angular, Vue.js, TypeScript, Ionic, Material Design.
*   **Cloud & Infra:** AWS, Azure, Linux, Docker, Kubernetes, CI/CD.
*   **Dados:** PostgreSQL (Expert), Oracle, SQL Server, Big Data Analytics.

### Certificações e Credenciais Técnicas
*   **AWS Certified Cloud Quest Practitioner** – Amazon Web Services
*   **SCEA** – Sun Certified Enterprise Architect for JEE (Arquitetura e Design)
*   **SCJP** – Sun Certified Java Programmer
*   **SCWCD** – Sun Certified Web Component Developer
*   **SCBCD** – Sun Certified Business Component Developer
*   **OCMAD** – Oracle Certified Mobile Application Developer
*   **PCEP-30-02** – Certified Entry-Level Python Programmer

### Formação Acadêmica
**Pós-Graduações e MBAs:**
*   Cloud Computing (Em andamento)
*   Administração de Banco de Dados (PostgreSQL)
*   IA Generativa
*   Data Science & Big Data Analytics
*   Internet das Coisas (IoT)
*   MBA em Gestão Analítica com BI e Big Data.

**Graduação:**
*   Bacharelado em Sistemas de Informação (Em andamento)
*   Tecnólogo em Análise e Desenvolvimento de Sistemas
*   Técnico em Desenvolvimento de Software

### Contato
*   LinkedIn
*   Email
*   WhatsApp
*   +55 11 91195-1297

---

# Guia de Execução e Testes
### Instruções para Build, Deploy e Verificação

### 1. Build e Execução (Docker)
Para subir todo o ambiente (Banco, EJB/WildFly, Backend/Spring e Frontend/Nginx), execute na raiz do projeto:


### 2. Executar Testes Unitários (EJB)
Para validar as regras de negócio e correções no módulo EJB, navegue até a pasta `ejb-module` e execute:


### 3. Executar Testes Unitários (Backend)
Para validar a API Spring Boot e serviços, navegue até a pasta `backend-module` e execute:


### 4. Acesso e Documentação
*   **Aplicação Frontend:** http://localhost:4200
*   **Documentação OpenAPI (Swagger):** http://localhost:8081/swagger-ui/index.html
