# Avaliação e recomendações para Java 17

**Escopo:** arquivos Java de produção e teste, configuração Maven, Docker e propriedades da aplicação em `backend/proofchain`.

**Inventário analisado:** 194 arquivos Java em `src/main/java`, 21 em `src/test/java`, além das configurações de build e execução listadas abaixo. O objetivo é indicar a prontidão para Java 17 e melhorias de código relacionadas; nenhuma migração ou alteração de código-fonte foi feita.

## Conclusão executiva

O backend **já está configurado para compilar com Java 17**: `pom.xml` usa Spring Boot `3.3.10` e declara `<java.version>17</java.version>`. O bytecode previamente gerado tem major version 61, correspondente ao Java 17. Não foram encontrados usos evidentes de linguagem ou APIs que exijam uma versão posterior ao Java 17.

O desalinhamento principal é o [Dockerfile](./proofchain/Dockerfile): tanto a etapa de build quanto a imagem de execução usam Java 21. Isso não impede que bytecode Java 17 execute no Java 21, mas também não comprova que o build e o runtime de produção funcionem de fato com Java 17.

**Recomendação central:** manter o baseline Maven Java 17 e alinhar as imagens Docker para Java 17. Antes de aprovar a atualização, executar build e testes numa JDK 17 real e resolver os testes atualmente falhando. Não é necessário reescrever os `if` existentes apenas para “modernizar” o código.

## Configuração e compatibilidade

| Arquivo | Situação observada | Recomendação |
|---|---|---|
| [proofchain/pom.xml](./proofchain/pom.xml) | Spring Boot `3.3.10`; `<java.version>17</java.version>`. O parent do Spring Boot fornece a configuração do compilador. | Nenhuma mudança obrigatória para Java 17. Opcionalmente explicitar/verificar o `release` efetivo e fixá-lo em CI para evitar divergência futura. Atualização de Spring Boot deve ser uma iniciativa separada, com análise de compatibilidade e segurança própria. |
| [proofchain/Dockerfile](./proofchain/Dockerfile) | Build usa `eclipse-temurin:21-jdk`; execução usa `eclipse-temurin:21-jre-alpine`. | Se Java 17 é o runtime requerido, usar imagens JDK/JRE 17 e validar a imagem final. Este é o principal ajuste para alinhar produção ao requisito. |
| [proofchain/docker-compose.yml](./proofchain/docker-compose.yml) | O serviço API usa a imagem construída pelo Dockerfile. A variável passada para o segredo JWT tem nome diferente da propriedade consumida pela aplicação. | Segue o runtime do Dockerfile; alinhar a variável do segredo ao nome realmente lido pela aplicação. Não é incompatibilidade Java, mas pode impedir a configuração correta do token. |
| [proofchain/.mvn/wrapper/maven-wrapper.properties](./proofchain/.mvn/wrapper/maven-wrapper.properties) | Maven Wrapper `3.9.12`; nenhum Gradle encontrado. | Sem alteração necessária para Java 17. |
| [proofchain/src/main/resources/application.properties](./proofchain/src/main/resources/application.properties) | Define as propriedades JWT e ativa o perfil `dev` por padrão. | Sem ajuste Java 17. Revisar/remover comentários com valor de segredo e centralizar configuração tipada se houver mudança posterior; não manter segredos de exemplo no repositório. |
| [proofchain/src/main/resources/application-dev.properties](./proofchain/src/main/resources/application-dev.properties) | Credenciais de banco declaradas diretamente no arquivo e `ddl-auto=update`. | Sem ajuste Java 17. Preferir variáveis de ambiente para credenciais e migrations controladas para evitar alteração automática de schema. |
| [proofchain/src/main/resources/application-prod.properties](./proofchain/src/main/resources/application-prod.properties) | `ddl-auto=update`; declara também `jwt.secret`, enquanto o serviço JWT usa `security.jwt.secret`. | Sem ajuste Java 17. Corrigir a propriedade não consumida e preferir `ddl-auto=validate` com migrations no ambiente de produção. |
| `proofchain/dockerfile.txt` | Também referencia Java 21; copia um JAR com nome fixo. | É um arquivo auxiliar, não o Dockerfile ativo indicado pelo Compose. Se for usado em algum fluxo de deploy, alinhar a imagem à versão 17 e confirmar que o nome do JAR corresponde ao artefato Maven. |
| `proofchain/ .dockerignore` | O nome observado contém um espaço inicial antes de `.dockerignore`. | Sem impacto Java; se era para ser o arquivo de exclusão do Docker, corrigir o nome para `.dockerignore` em mudança separada. |
| `proofchain/.env` | Arquivo de ambiente presente; valores não foram lidos nem reproduzidos neste relatório. | Não há ajuste Java intrínseco. Conferir localmente se os nomes das variáveis correspondem aos placeholders da aplicação e do Compose; manter valores secretos fora do versionamento. |
| `proofchain/database/manual-migrations/V20260930_01__participant_cpf_unique_per_institution.sql` | Migration PostgreSQL, sem configuração de compilador Java. | Sem ajuste Java 17. Garantir que o processo de migrations seja executado antes de usar `ddl-auto=validate` em produção. |

O parent Maven normalmente traduz `java.version` para o nível de compilação configurado. Ainda assim, a prova definitiva para o ambiente desejado é compilar e executar em JDK 17, não apenas gerar bytecode compatível a partir de uma JDK mais nova.

### Recursos Java já compatíveis

- Records: usados em DTOs como `UserReturn` e `CourseClassReturn`; disponíveis desde Java 16.
- Pattern matching de `instanceof`: disponível desde Java 16.
- Text blocks e `String.formatted(...)`: disponíveis antes do Java 17.
- `Stream.toList()`: disponível desde Java 16.
- APIs `jakarta.*` estão alinhadas ao Spring Boot 3; `javax.crypto.SecretKey` pertence ao Java SE e não indica dependência antiga de Java EE.
- Não foi localizado uso evidente de APIs introduzidas após Java 17, APIs Java removidas ou anotações `@Deprecated` no código fonte examinado.

## Melhorias recomendadas no código

As sugestões abaixo são **melhorias de manutenção**, não requisitos para a compatibilidade Java 17.

| Arquivos | Recomendação |
|---|---|
| `src/main/java/com/proofchain/admin/institution/application/handler/CreateInstitutionHandler.java` | O `switch` existente por ID de plano é apropriado, mas pode virar uma switch expression para reduzir atribuições mutáveis. Melhor ainda, substituir IDs mágicos por uma configuração/enum de plano. A condição booleana do CNPJ não deve ser convertida artificialmente para `switch`; a regra privilegiada deve sair do dado de CNPJ e ser tratada por configuração/política explícita. |
| `src/main/java/com/proofchain/admin/institution/application/handler/CreateInstitutionHandler.java`; `src/main/java/com/proofchain/admin/institution/application/query/ListOneInstitutionHandler.java`; `src/main/java/com/proofchain/business/course/application/handler/CreateCourseHandler.java`; `src/main/java/com/proofchain/business/course/application/handler/ListOneCourseHandler.java`; `src/main/java/com/proofchain/business/courseClass/application/handler/CreateCourseClassHandler.java`; `src/main/java/com/proofchain/business/instructor/application/handler/CreateInstructorHandler.java`; `src/main/java/com/proofchain/business/participant/aplication/handler/UpdateParticipantHandler.java`; `src/main/java/com/proofchain/business/participant/aplication/handler/DeleteParticipantHandler.java`; `src/main/java/com/proofchain/business/participant/aplication/query/ListOneParticipantQuery.java`; `src/main/java/com/proofchain/user/applications/handler/ResetPasswordHandler.java`; `src/main/java/com/proofchain/auth/service/ResetPasswordService.java` | Há chamadas a `Optional.get()` depois de verificações de presença. Para reduzir repetição e risco de acesso sem guarda, capturar o valor uma vez com `orElseThrow(...)` e continuar usando a referência não opcional. Isso não exige Java 17. |
| `src/main/java/com/proofchain/shared/exception/GlobalExceptionHandler.java`; `src/main/java/com/proofchain/admin/institution/application/handler/UpdateInstitutionHandler.java`; `src/main/java/com/proofchain/admin/institution/infrastructure/repository/storage/UploadImageToRF2.java` | Substituir `printStackTrace()` por logging estruturado com SLF4J, níveis adequados e contexto útil, sem devolver detalhes internos ao cliente. |
| `src/main/java/com/proofchain/shared/util/EmailService.java` | Substituir injeção de campo por injeção via construtor e, numa evolução de configuração, agrupar propriedades de e-mail com `@ConfigurationProperties`. |
| `src/main/java/com/proofchain/shared/security/JwtService.java` | `java.util.Date` continua compatível; considerar `Instant`/`Duration` internamente para tornar cálculos temporais mais claros, convertendo somente na fronteira exigida pela biblioteca JWT. |
| `src/main/java/com/proofchain/admin/featurePlan/aplicattion/command/CreateFeatureCommand.java` | Remover a importação aparentemente não utilizada de `jdk.jfr.SettingDefinition`. Não é bloqueio Java 17. |

**Critério para `if` versus `switch`:** usar `switch` quando houver seleção entre vários valores discretos (por exemplo, enum ou tipo de plano) e a estrutura ficar mais legível. Manter `if` para condições booleanas, validações independentes e guard clauses. Converter todas as cadeias mecanicamente tende a piorar a clareza e não aumenta compatibilidade.

## Verificação executada

- Ambiente local: JDK `21.0.10`, Maven Wrapper `3.9.12`. Não havia JDK 17 ativa, portanto não foi possível afirmar que a aplicação foi executada em runtime Java 17.
- Comando: `mvnw test`. A compilação de código e testes ocorreu — a suíte chegou a executar **121 testes** — mas o build terminou com falhas: **4 falhas e 1 erro**, todos em `com.proofchain.courseClass.unitTest.UNI_01_CreateCourseClassHandlerTest`. As falhas chegam a `CreateCourseClassHandler.create` com `RequestCourseClassCommand` nulo. Esse resultado não demonstra incompatibilidade Java 17, porém bloqueia a aprovação da suíte até que os testes/fixture sejam corrigidos.
- O build dos testes usando JDK 21 não substitui execução com JDK 17.

## Plano de atualização recomendado

1. Alinhar Docker build e runtime à JDK/JRE 17.
2. Corrigir as falhas atuais da suíte de testes sem misturá-las com mudanças de estilo.
3. Executar `mvnw clean verify` em ambiente JDK 17 e conferir que compilação, testes e empacotamento passam.
4. Executar a imagem resultante em runtime Java 17 e validar os fluxos críticos (autenticação/JWT, persistência, e-mail e upload).
5. Em PRs separados, tratar as melhorias opcionais de `Optional`, logging, configuração externa e regras de plano, com testes próprios.

## Inventário por arquivo

As listas abaixo enumeram os arquivos Java examinados. Exceto pelos oito arquivos destacados em “Observações específicas”, a avaliação para cada item é: **não foi identificado ajuste de compatibilidade Java 17; manter o código atual para a atualização de runtime e tratar refatorações apenas quando houver benefício funcional/legibilidade demonstrável.**

### Observações específicas

| Arquivo (relativo a `backend/proofchain`) | Recomendação |
|---|---|
| `src/main/java/com/proofchain/admin/featurePlan/aplicattion/command/CreateFeatureCommand.java` | Remover import aparentemente não usado `jdk.jfr.SettingDefinition`; sem impacto na compatibilidade. |
| `src/main/java/com/proofchain/admin/institution/application/handler/CreateInstitutionHandler.java` | Switch por plano já é válido; switch expression/configuração por enum é opcional. Não converter condição booleana de CNPJ em switch. |
| `src/main/java/com/proofchain/shared/security/SecurityUtils.java` | Pattern matching de `instanceof` está disponível em Java 17; sem alteração necessária. |
| `src/main/java/com/proofchain/shared/util/EmailService.java` | Text blocks e `String.formatted()` são compatíveis; considerar injeção por construtor como melhoria independente. |
| `src/main/java/com/proofchain/user/applications/handler/ListAllUserHandler.java` | `Stream.toList()` é compatível; sem alteração necessária. |
| `src/main/java/com/proofchain/business/courseClass/interfaces/dto/response/CourseClassReturn.java` | `Stream.toList()` é compatível; sem alteração necessária. |
| `src/main/java/com/proofchain/business/courseClass/application/handler/ListAllCourseClassHandler.java` | `Stream.toList()` é compatível; sem alteração necessária. |
| `src/main/java/com/proofchain/business/instructor/application/query/ListAllInstructorHandler.java` | `Stream.toList()` é compatível; sem alteração necessária. |

### Código principal sem observação Java 17 específica

| Diretório (prefixo dos nomes listados) | Arquivos |
|---|---|
| `src/main/java/com/proofchain/` | `ProofchainApplication.java` |
| `src/main/java/com/proofchain/admin/featurePlan/aplicattion/command/` | `DeleteFeatureCommand.java`, `UpdateFeatureCommand.java` |
| `src/main/java/com/proofchain/admin/featurePlan/aplicattion/handler/` | `CreateFeatureHandler.java`, `DeleteFeatureHandler.java`, `UpdateFeatureHandler.java` |
| `src/main/java/com/proofchain/admin/featurePlan/aplicattion/query/` | `GetFeatureQueryHandler.java`, `ListAllFeatureQueryHandler.java` |
| `src/main/java/com/proofchain/admin/featurePlan/domain/model/` | `FeaturePlan.java` |
| `src/main/java/com/proofchain/admin/featurePlan/domain/model/enuns/` | `FeaturePlansEnum.java` |
| `src/main/java/com/proofchain/admin/featurePlan/infrastructure/repository/` | `FeatureRepository.java` |
| `src/main/java/com/proofchain/admin/featurePlan/interfaces/controller/` | `FeatureController.java` |
| `src/main/java/com/proofchain/admin/featurePlan/interfaces/dto/request/` | `CreateFeatureRequest.java`, `UpdateFeatureRequest.java` |
| `src/main/java/com/proofchain/admin/featurePlan/interfaces/dto/response/` | `FeatureResponse.java`, `FeatureSumaryResponse.java` |
| `src/main/java/com/proofchain/admin/institution/application/command/` | `CreateInstitutionCommand.java`, `DeleteInstitutionCommand.java`, `UpdateInstitutionCommand.java` |
| `src/main/java/com/proofchain/admin/institution/application/handler/` | `DeleteInstitutionHandler.java`, `UpdateInstitutionHandler.java` |
| `src/main/java/com/proofchain/admin/institution/application/query/` | `ListAllInstitutionHandler.java`, `ListOneInstitutionHandler.java` |
| `src/main/java/com/proofchain/admin/institution/domain/model/` | `Institution.java` |
| `src/main/java/com/proofchain/admin/institution/infrastructure/repository/` | `InstitutionRepository.java` |
| `src/main/java/com/proofchain/admin/institution/infrastructure/repository/storage/` | `DownloadImageToRF2.java`, `R2Config.java`, `UploadImageToRF2.java` |
| `src/main/java/com/proofchain/admin/institution/interfaces/controller/` | `InstitutionController.java` |
| `src/main/java/com/proofchain/admin/institution/interfaces/dtos/request/` | `CreateInstitutionRequestDto.java`, `UpdateInstitutionRequest.java` |
| `src/main/java/com/proofchain/admin/institution/interfaces/dtos/response/` | `InstitutionResponse.java`, `InstitutionSumaryResponse.java` |
| `src/main/java/com/proofchain/admin/payment/` | `Payments.java`, `StatusPayment.java` |
| `src/main/java/com/proofchain/admin/plan/aplication/command/` | `PlansCreateCommand.java`, `UpdatePlanCommand.java` |
| `src/main/java/com/proofchain/admin/plan/aplication/handler/` | `CreatePlansHandler.java`, `DeletePlansHandler.java`, `UpdatePlansHandler.java` |
| `src/main/java/com/proofchain/admin/plan/aplication/query/` | `GetPlanQueryHandler.java`, `ListPlanQueryHandler.java` |
| `src/main/java/com/proofchain/admin/plan/domain/model/` | `Plans.java` |
| `src/main/java/com/proofchain/admin/plan/infrastructure/repository/` | `PlansRepository.java` |
| `src/main/java/com/proofchain/admin/plan/interfaces/controller/` | `PlanController.java` |
| `src/main/java/com/proofchain/admin/plan/interfaces/dto/request/` | `CreatePlanRequest.java`, `UpdatePlanRequest.java` |
| `src/main/java/com/proofchain/admin/plan/interfaces/dto/response/` | `PlanResponse.java`, `PlanSumaryResponse.java` |
| `src/main/java/com/proofchain/admin/subscription/application/command/` | `CancelSubscriptionCommand.java`, `CreateSubscriptionCommand.java`, `UpdateSubscriptionCommand.java` |
| `src/main/java/com/proofchain/admin/subscription/application/handler/` | `CancelSubscriptionHandler.java`, `CreateSubscriptionHandler.java`, `UpdateSubscriptionHandler.java` |
| `src/main/java/com/proofchain/admin/subscription/application/query/` | `GetSubscriptionQueryHandler.java`, `ListSubscriptionQueryHandler.java` |
| `src/main/java/com/proofchain/admin/subscription/domain/enuns/` | `BillingType.java`, `StatusSubscription.java` |
| `src/main/java/com/proofchain/admin/subscription/domain/model/` | `Subscriptions.java` |
| `src/main/java/com/proofchain/admin/subscription/dto/request/` | `SubscriptionDto.java` |
| `src/main/java/com/proofchain/admin/subscription/infrastructure/repository/` | `SubscriptionRepository.java` |
| `src/main/java/com/proofchain/admin/subscription/interfaces/controller/` | `SubscriptionController.java` |
| `src/main/java/com/proofchain/admin/subscription/interfaces/dto/request/` | `CreateSubscriptionRequest.java`, `UpdateSubscriptionRequest.java` |
| `src/main/java/com/proofchain/admin/subscription/interfaces/dto/response/` | `SubscriptionResponse.java`, `SubscriptionSummaryResponse.java` |
| `src/main/java/com/proofchain/auth/Entity/` | `PasswordResetToken.java` |
| `src/main/java/com/proofchain/auth/controller/` | `AuthController.java` |
| `src/main/java/com/proofchain/auth/dtos/` | `AuthRequest.java`, `AuthResponse.java`, `NewPasswordDto.java`, `RefreshRequest.java`, `UserSummaryDto.java` |
| `src/main/java/com/proofchain/auth/repository/` | `PasswordResetTokenRepository.java` |
| `src/main/java/com/proofchain/auth/service/` | `AuthService.java`, `ResetPasswordService.java` |
| `src/main/java/com/proofchain/business/certificate/` | `Certificate.java`, `CertificateAuthentication.java` |
| `src/main/java/com/proofchain/business/course/application/command/` | `CreateCourseCommand.java`, `UpdateCourseCommand.java` |
| `src/main/java/com/proofchain/business/course/application/handler/` | `CreateCourseHandler.java`, `DeleteCourseHandler.java`, `ListAllCourseHandler.java`, `ListOneCourseHandler.java`, `UpdateCourseHandler.java` |
| `src/main/java/com/proofchain/business/course/domain/model/` | `Course.java` |
| `src/main/java/com/proofchain/business/course/infrastructure/repository/` | `CourseRepository.java` |
| `src/main/java/com/proofchain/business/course/interfaces/controller/` | `CourseController.java` |
| `src/main/java/com/proofchain/business/course/interfaces/dto/request/` | `CourseRequestDto.java` |
| `src/main/java/com/proofchain/business/course/interfaces/dto/response/` | `CourseResponse.java`, `FullCourseResponse.java` |
| `src/main/java/com/proofchain/business/courseClass/application/command/` | `RequestCourseClassCommand.java` |
| `src/main/java/com/proofchain/business/courseClass/application/handler/` | `CreateCourseClassHandler.java` |
| `src/main/java/com/proofchain/business/courseClass/domain/model/` | `CourseClass.java` |
| `src/main/java/com/proofchain/business/courseClass/infrastructure/repository/` | `CourseClassRepository.java` |
| `src/main/java/com/proofchain/business/courseClass/interfaces/controller/` | `CourseClassController.java` |
| `src/main/java/com/proofchain/business/courseClass/interfaces/dto/request/` | `RequestCourseClassDto.java` |
| `src/main/java/com/proofchain/business/instructor/application/command/` | `CreateInstructorCommand.java`, `UpdateInstructorCommand.java` |
| `src/main/java/com/proofchain/business/instructor/application/handler/` | `CreateInstructorHandler.java`, `DeleteInstructorHandler.java`, `UpdateInstructorHandler.java` |
| `src/main/java/com/proofchain/business/instructor/application/query/` | `GetOneInstructorHandler.java` |
| `src/main/java/com/proofchain/business/instructor/domain/model/` | `Instructor.java` |
| `src/main/java/com/proofchain/business/instructor/insfrastructure/repository/` | `InstructorRepository.java` |
| `src/main/java/com/proofchain/business/instructor/interfaces/controller/` | `InstructorController.java` |
| `src/main/java/com/proofchain/business/instructor/interfaces/dto/request/` | `InstructorRequest.java`, `UpdateInstructor.java` |
| `src/main/java/com/proofchain/business/instructor/interfaces/dto/response/` | `InstructorResponse.java`, `InstructorsSumaryResponse.java` |
| `src/main/java/com/proofchain/business/participant/aplication/command/` | `CreateParticipantCommand.java`, `UpdateParticipantCommand.java` |
| `src/main/java/com/proofchain/business/participant/aplication/handler/` | `CreateParticipantHandler.java`, `DeleteParticipantHandler.java`, `UpdateParticipantHandler.java` |
| `src/main/java/com/proofchain/business/participant/aplication/query/` | `ListAllSumaryParticipantQuery.java`, `ListOneParticipantQuery.java` |
| `src/main/java/com/proofchain/business/participant/domain/model/` | `Participant.java` |
| `src/main/java/com/proofchain/business/participant/infrastructure/repository/` | `ParticipantRepository.java` |
| `src/main/java/com/proofchain/business/participant/interfaces/controller/` | `ParticipantController.java` |
| `src/main/java/com/proofchain/business/participant/interfaces/dto/request/` | `ParticipantRequest.java`, `ParticipantUpdate.java` |
| `src/main/java/com/proofchain/business/participant/interfaces/dto/response/` | `ParticipantResponse.java`, `ParticipantSumaryResponse.java` |
| `src/main/java/com/proofchain/shared/domain/model/` | `BaseEntity.java`, `SystemBootstrap.java` |
| `src/main/java/com/proofchain/shared/exception/` | `AlreadyExistsException.java`, `BaseException.java`, `BusinessException.java`, `ForbiddenException.java`, `GlobalExceptionHandler.java`, `InternalServerException.java`, `InvalidTokenExceptions.java`, `NotFoundException.java`, `PasswordExceptions.java`, `ResendTokenException.java`, `ResourceLimitExceededException.java`, `ResponseError.java`, `UnauthorizedException.java` |
| `src/main/java/com/proofchain/shared/exception/messages/` | `AuthMessages.java`, `BaseTokenException.java`, `CertificateMessages.java`, `CourseMessages.java`, `CouseClassMessages.java`, `FeaturePlanMessages.java`, `InstitutionMessages.java`, `InstructorMessages.java`, `ParticipantMessages.java`, `PasswordMessages.java`, `PlanMessages.java`, `SubscriptionMessages.java`, `TokenMessages.java`, `UserMessage.java` |
| `src/main/java/com/proofchain/shared/security/` | `JwtAuthenticationEntryPoint.java`, `JwtAuthenticationFilter.java`, `JwtService.java`, `SecurityBeansConfig.java`, `SecurityConfig.java`, `SecurityFacade.java`, `TenantContext.java`, `UserDetailsImpl.java`, `UserDetailsServiceImpl.java` |
| `src/main/java/com/proofchain/shared/util/` | `TenantValidation.java`, `TestJwtFactory.java`, `textNormalize.java` |
| `src/main/java/com/proofchain/user/applications/command/` | `CreateUserCommand.java`, `NewPasswordCommand.java`, `TokenValidationCommand.java`, `UpdateUserCommand.java` |
| `src/main/java/com/proofchain/user/applications/handler/` | `CreateUserHandler.java`, `DeleteUserHandler.java`, `ListOneUserHandler.java`, `ResetPasswordHandler.java`, `UpdateUserHandler.java` |
| `src/main/java/com/proofchain/user/domain/exception/` | `UserNotFoundException.java`, `UserRegisteredException.java` |
| `src/main/java/com/proofchain/user/domain/model/` | `User.java`, `UserRole.java` |
| `src/main/java/com/proofchain/user/infrastructure/repository/` | `UserRepository.java` |
| `src/main/java/com/proofchain/user/interfaces/controller/` | `UserController.java` |
| `src/main/java/com/proofchain/user/interfaces/dto/request/` | `NewPasswordDto.java`, `TokenValidationDto.java`, `UserRequestDto.java`, `UserUpdateDto.java` |
| `src/main/java/com/proofchain/user/interfaces/dto/response/` | `UserReturn.java` |

### Testes sem observação de compatibilidade Java 17

Recomendação para cada arquivo desta tabela: sem mudança de linguagem/API para Java 17. A classe de teste de turma tem falhas na execução atual, registradas na seção “Verificação executada”; essas falhas devem ser resolvidas antes de usar a suíte como critério de aprovação.

| Diretório (prefixo dos nomes listados) | Arquivos |
|---|---|
| `src/test/java/com/proofchain/admin/institution/intTest/` | `INT_01_InstitutionRepositoryTest.java`, `INT_02_InstitutionControllerTest.java` |
| `src/test/java/com/proofchain/admin/institution/uniTest/` | `UNI_01_InstitutionTest.java`, `UNI_02_CreateInstitutionHandlerTest.java`, `UNI_03_UpdateInstitutionHandlerTest.java`, `UNI_04_DeleteInstitutionHandlerTest.java`, `UNI_05_InstitutionQueryHandlerTest.java` |
| `src/test/java/com/proofchain/auth/unitTest/` | `UNI_01_AuthServiceTest.java`, `UNI_02_JwtServiceTest.java` |
| `src/test/java/com/proofchain/business/instructor/unitTest/` | `ListAllInstructorHandlerTest.java` |
| `src/test/java/com/proofchain/course/unitTest/` | `UNI_01_CreateCourseHandlerTest.java`, `UNI_02_UpdateCourseHandlerTest.java`, `UNI_03_DeleteCourseHandlerTest.java`, `UNI_04_ListAllCourseHandlerTest.java`, `UNI_05_ListOneCourseHandlerTest.java` |
| `src/test/java/com/proofchain/courseClass/unitTest/` | `UNI_01_CreateCourseClassHandlerTest.java` |
| `src/test/java/com/proofchain/user/unitTest/` | `UNI_01_CreateUserHandlerTest.java`, `UNI_02_UpdateUserHandlerTest.java`, `UNI_03_DeleteUserHandlerTest.java`, `UNI_04_ListAllUserHandlerTest.java`, `UNI_05_ListOneUserHandlerTest.java` |
