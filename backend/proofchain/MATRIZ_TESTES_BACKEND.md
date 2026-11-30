# Matriz de testes do backend ProofChain

## Escopo e legenda

Inventário baseado em `backend/proofchain/src/main` e `src/test`.

- **[Existe]**: classe de teste encontrada; não significa que foi executada ou aprovada.
- **[Proposto]**: teste necessário não localizado na suíte atual.
- **[Bloqueado]**: depende de funcionalidade ausente ou de decisão de contrato.

Não duplicar testes triviais de getters/setters gerados. Para repositórios Spring Data, priorizar queries customizadas, filtros multi-tenant, exclusão lógica, constraints e projeções usando banco de teste.

## 1. Módulo `admin`

### 1.1 `admin.institution`

#### `InstitutionTest` (domínio)
- [ ] `shouldAcceptValidCnpj`
- [ ] `shouldRejectInvalidCnpj`
- [ ] `shouldApplyUpdateFromRequest`
- [ ] `shouldPreserveFieldsNotIncludedInUpdate`
- [ ] `shouldKeepDeletedAtAndActiveStateIndependent`

#### `InstitutionRepositoryTest` (persistência)
- [ ] `shouldFindInstitutionByCnpjWhenNotDeleted`
- [ ] `shouldFindInstitutionByIdWhenNotDeleted`
- [ ] `shouldListOnlyInstitutionsThatAreNotDeleted`
- [ ] `shouldCheckExistenceOnlyForInstitutionsThatAreNotDeleted`
- [ ] `shouldFindInstitutionByCnpjIncludingDeletedWhenRequested`

#### `CreateInstitutionHandlerTest` (aplicação)
- [ ] `shouldCreateInstitutionAdminUserAndSubscriptionForValidRequest`
- [ ] `shouldEncodeAdminPasswordBeforeSaving`
- [ ] `shouldAssignExpectedRoleForInstitutionCnpj`
- [ ] `shouldRejectMissingOrWrongLengthCnpj`
- [ ] `shouldRejectMissingOrTooShortInstitutionName`
- [ ] `shouldRejectMissingEmail`
- [ ] `shouldRejectDuplicateActiveCnpj`
- [ ] `shouldRejectEmailAlreadyUsedByAnotherUser`
- [ ] `shouldRejectRequestWhenPlanDoesNotExist`
- [ ] `shouldReactivatePreviouslyDeletedInstitution`
- [ ] `shouldNotLeavePartialRecordsWhenCreationFails`

#### `UpdateInstitutionHandlerTest` (aplicação)
- [ ] `shouldUpdateInstitutionInAuthenticatedTenant`
- [ ] `shouldRejectMissingTenant`
- [ ] `shouldRejectDeletedOrNonexistentInstitution`
- [ ] `shouldRejectUpdatingInstitutionOutsideAuthenticatedTenant`
- [ ] `shouldUpdateCurrentInstitutionWithoutReplacingUnsentImages`
- [ ] `shouldReplaceLogoAndSignatureAfterSuccessfulUpload`
- [ ] `shouldKeepInstitutionDataConsistentWhenUploadFails`
- [ ] `shouldNotDeleteOldImageWhenReplacementUploadFails`

#### `DeleteInstitutionHandlerTest` (aplicação)
- [ ] `shouldSetDeletedAtAndDeactivateInstitution`
- [ ] `shouldRejectMissingTenant`
- [ ] `shouldRejectNonexistentOrAlreadyDeletedInstitution`
- [ ] `shouldRejectDeletingInstitutionOutsideAuthorizedScope`
- [ ] `shouldNotDeleteAssociatedDataUnlessCascadeIsRequired`

#### `InstitutionQueryHandlerTest` (aplicação)
- [ ] `shouldReturnCurrentInstitutionFromAuthenticatedTenant`
- [ ] `shouldRejectCurrentInstitutionWhenTenantDoesNotExist`
- [ ] `shouldReturnInstitutionByCnpj`
- [ ] `shouldRejectUnknownOrDeletedCnpj`
- [ ] `shouldListActiveInstitutions`
- [ ] `shouldHandleEmptyInstitutionListAccordingToApiContract`
- [ ] `shouldGenerateImageUrlsOnlyWhenImageKeysExist`

#### `InstitutionControllerIT` (HTTP e autorização)
- [ ] `shouldRegisterInstitutionAndReturnCreated`
- [ ] `shouldRejectInvalidRegistrationPayload`
- [ ] `shouldAllowInstitutionUpdateOnlyForAdmin`
- [ ] `shouldAllowCurrentInstitutionOperationsForAdminAndSuperAdmin`
- [ ] `shouldRestrictInstitutionListingAndDeletionToSuperAdmin`
- [ ] `shouldReturnExpectedStatusAndBodyForEachEndpoint`
- [ ] `shouldValidateMultipartDataAndOptionalImageParts`

### 1.2 `admin.plan`

#### `PlansTest` e `PlansRepositoryTest`
- [ ] `shouldPersistPlanFieldsAndBillingType`
- [ ] `shouldMapBillingTypeConsistentlyAcrossPersistence`
- [ ] `shouldFindPlanByName`
- [ ] `shouldReturnEmptyWhenPlanNameDoesNotExist`

#### `CreatePlansHandlerTest`
- [ ] `shouldCreatePlanWithValidData`
- [ ] `shouldRejectDuplicatePlanName`
- [ ] `shouldRejectCreationWhenTenantIsInvalid`
- [ ] `shouldPersistAllPlanFields`
- [ ] `shouldNotPersistPlanWhenValidationFails`
- [ ] `shouldRejectInvalidPriceDurationOrCertificateLimit` (após definir regras)

#### `PlanControllerIT`
- [ ] `shouldCreatePlanAndReturnCreated`
- [ ] `shouldRejectInvalidPlanRequest`
- [ ] `shouldRequireTheConfiguredAdminRole`

**[Bloqueado]** `GetPlanQueryHandler`, `ListPlanQueryHandler`, `UpdatePlansHandler` e `DeletePlansHandler` são stubs/TODO.

### 1.3 `admin.featurePlan`

#### `FeaturePlanTest` e `FeatureRepositoryTest`
- [ ] `shouldPersistFeaturePlanAndQuantity`
- [ ] `shouldPersistFeatureEnumUsingExpectedRepresentation`
- [ ] `shouldDetectFeatureAlreadyAssociatedWithPlan`
- [ ] `shouldNotConfuseSameFeatureAcrossDifferentPlans`
- [ ] `shouldDetectFeatureByIdAndPlan`

#### `CreateFeatureHandlerTest`
- [ ] `shouldCreateFeatureForExistingPlan`
- [ ] `shouldRejectNonexistentPlan`
- [ ] `shouldRejectDuplicateFeatureWithinSamePlan`
- [ ] `shouldAllowSameFeatureForDifferentPlans`
- [ ] `shouldRejectCreationWhenTenantIsInvalid`
- [ ] `shouldPersistRequestedQuantity`
- [ ] `shouldNotPersistFeatureWhenValidationFails`

#### `DeleteFeatureHandlerTest`
- [ ] `shouldDeleteFeatureBelongingToSpecifiedPlan`
- [ ] `shouldRejectFeatureNotBelongingToSpecifiedPlan`
- [ ] `shouldRejectDeletionWhenTenantIsInvalid`
- [ ] `shouldNotDeleteFeatureWhenValidationFails`

#### `FeatureControllerIT`
- [ ] `shouldCreateFeatureAsSuperAdmin`
- [ ] `shouldRejectFeatureCreationForOtherRoles`
- [ ] `shouldRejectInvalidFeatureRequest`

**[Bloqueado]** Consultas de feature e handler de atualização estão TODO; a controller só expõe cadastro.

### 1.4 `admin.subscription` e `admin.payment`

#### `SubscriptionsRepositoryTest` e `PaymentsTest`
- [ ] `shouldDeleteSubscriptionsByInstitution`
- [ ] `shouldPersistSubscriptionRelationsAndStatuses`
- [ ] `shouldPersistPaymentStatusAmountAndPaidAt`
- [ ] `shouldPersistRawWebhookPayload`

**[Bloqueado]** `CreateSubscriptionHandler`, `CancelSubscriptionHandler` e `UpdateSubscriptionHandler` não estão implementados; `SubscriptionController` está vazia. Testes de ciclo de assinatura e Mercado Pago aguardam os casos de uso e contratos.

## 2. Módulo `user`

### 2.1 `user.domain`

#### `UserTest` (domínio)
- [ ] `shouldCreateActiveUserWithInstitutionAndRole`
- [ ] `shouldCreateUserWithProvidedEncodedPassword`
- [ ] `shouldCreateUpdatedUserWithRequestedFields`
- [ ] `shouldNotExposePasswordInUserResponse`

#### `UserRepositoryTest`
- [ ] `shouldFindUserByEmailWithinInstitution`
- [ ] `shouldFindUserByIdWithinInstitution`
- [ ] `shouldListUsersOnlyForActiveInstitution`
- [ ] `shouldFindOnlyActiveUserForDeletion`
- [ ] `shouldCheckEmailUniquenessWithinInstitution`
- [ ] `shouldCheckEmailUniquenessGlobally`

### 2.2 `user.application`

#### `CreateUserHandlerTest` **[Existe]**
- [x] `shouldCreateUserWithEncodedPassword`
- [x] `shouldRejectCreationWithoutAuthenticatedInstitution`
- [x] `shouldRejectNonExistentInstitution`
- [x] `shouldRejectCreationWithDuplicateEmail`
- [ ] `shouldNotPersistUserWhenValidationFails`

#### `UpdateUserHandlerTest` **[Existe]**
- [x] `shouldUpdateAuthenticatedUserData`
- [x] `shouldRejectUpdateOfNonExistentUser`
- [x] `shouldRejectUpdateOfUserFromAnotherInstitution`
- [x] `shouldRejectUpdateWhenTenantValidationFails`
- [ ] `shouldPreserveEmailAndPasswordWhenUpdatingOtherFields`

#### `DeleteUserHandlerTest` **[Existe]**
- [x] `shouldSoftDeleteAuthenticatedUser`
- [x] `shouldRejectDeletionOfNonExistentUser`
- [x] `shouldRejectDeletionOfAlreadyInactiveUserAsNotFound`
- [x] `shouldRejectDeletionWhenTenantValidationFails`
- [x] `shouldPreserveUserDataWhenDeactivating`

#### `ListAllUserHandlerTest` **[Existe]**
- [x] `shouldListUsersFromAuthenticatedInstitution`
- [x] `shouldReturnEmptyListWhenNoUsersExist`
- [x] `shouldRejectListingWhenTenantValidationFails`
- [ ] `shouldNotIncludeUsersFromAnotherInstitution`

#### `ListOneUserHandlerTest` **[Existe]**
- [x] `shouldReturnUserByEmailWithinAuthenticatedInstitution`
- [x] `shouldThrowNotFoundExceptionWhenUserDoesNotExist`
- [x] `shouldRejectQueryOfUserFromAnotherInstitution`
- [x] `shouldValidateTenantBeforeQueryingUser`
- [x] `shouldReturnInactiveUserWhenQueriedDirectly` (confirmar contrato)

### 2.3 `UserController`

#### `UserControllerIT`
- [ ] `shouldCreateUserAndReturnCreated`
- [ ] `shouldRejectInvalidUserRequest`
- [ ] `shouldRejectDuplicateEmailWithExpectedStatus`
- [ ] `shouldReturnUserForAuthorizedRole`
- [ ] `shouldListUsersForAuthorizedRole`
- [ ] `shouldUpdateUserAndReturnUpdatedRepresentation`
- [ ] `shouldDeactivateUserAndReturnExpectedResponse`
- [ ] `shouldRejectRequestsWithoutAuthentication`
- [ ] `shouldEnforceRoleRestrictionsForEveryEndpoint`

## 3. Módulo `business.course`

### 3.1 `course.domain`

#### `CourseTest` (domínio)
- [ ] `shouldCreateCourseWithNormalizedFields`
- [ ] `shouldRejectBlankName`
- [ ] `shouldRejectBlankDescription`
- [ ] `shouldRejectZeroOrNegativeHours`
- [ ] `shouldRejectMissingInstitution`
- [ ] `shouldUpdateCourseWithValidData`
- [ ] `shouldNotChangeCourseWhenUpdateDataIsInvalid`

#### `CourseRepositoryTest`
- [ ] `shouldFindCourseWithinInstitution`
- [ ] `shouldListOnlyNonDeletedCoursesForInstitution`
- [ ] `shouldCheckCourseNameWithinInstitution`
- [ ] `shouldAllowSameCourseNameInDifferentInstitutions`

### 3.2 `course.application`

#### `CreateCourseHandlerTest` **[Existe]**
- [x] `shouldCreateCourseWithValidData`
- [x] `shouldRejectCreationWhenTenantValidationFails`
- [x] `shouldRejectCreationWithDuplicateNameInInstitution`
- [x] `shouldNotPersistCourseWhenValidationFails`
- [ ] `shouldRejectMissingInstitutionInsteadOfFailingWithNoSuchElement`

#### `UpdateCourseHandlerTest` **[Existe]**
- [x] `shouldUpdateExistingCourseWithValidData`
- [x] `shouldRejectUpdateOfNonExistentCourse`
- [x] `shouldRejectUpdateOfCourseFromAnotherInstitution`
- [x] `shouldRejectUpdateWhenTenantValidationFails`
- [ ] `shouldAllowUpdatingCourseWithoutChangingItsName`
- [ ] `shouldRejectNameAlreadyUsedByAnotherCourse`

#### `DeleteCourseHandlerTest` **[Existe]**
- [x] `shouldPerformLogicalDeletionOfCourse`
- [x] `shouldRejectDeletionOfNonExistentCourse`
- [x] `shouldRejectDeletionOfCourseFromAnotherInstitution`
- [x] `shouldRejectDeletionWhenTenantValidationFails`
- [x] `shouldBeIdempotentWhenRepeatingCourseDeletion`

#### `ListAllCourseHandlerTest` **[Existe]**
- [x] `shouldListCoursesFromAuthenticatedInstitution`
- [x] `shouldReturnEmptyListWhenNoCoursesExist`
- [x] `shouldNotListCoursesFromAnotherInstitution`
- [ ] `shouldExcludeDeletedCourses`
- [x] `shouldRejectListingWhenTenantValidationFails`

#### `ListOneCourseHandlerTest` **[Existe]**
- [x] `shouldReturnCourseByIdInCurrentTenant`
- [x] `shouldRejectQueryOfNonExistentCourse`
- [x] `shouldRejectQueryOfCourseFromAnotherInstitution`
- [x] `shouldRejectQueryWhenTenantValidationFails`
- [x] `shouldMapEntityToCourseResponseCorrectly`

### 3.3 `CourseController`

#### `CourseControllerIT`
- [ ] `shouldCreateCourseWithExpectedStatus`
- [ ] `shouldRejectInvalidCoursePayload`
- [ ] `shouldListCoursesForAuthorizedRole`
- [ ] `shouldReturnCourseById`
- [ ] `shouldUpdateCourseAndReturnUpdatedFields`
- [ ] `shouldDeleteCourseAndReturnExpectedStatus`
- [ ] `shouldRejectCrossTenantCourseAccess`
- [ ] `shouldEnforceRoleRestrictionsForEveryEndpoint`

## 4. Módulo `business.participant`

### 4.1 `participant.domain` e persistência

#### `ParticipantTest`
- [ ] `shouldAcceptValidCpf`
- [ ] `shouldRejectInvalidCpf`
- [ ] `shouldRejectInvalidEmail`
- [ ] `shouldRejectInvalidPhoneFormat`
- [ ] `shouldRejectInvalidStateLength`
- [ ] `shouldRejectInvalidPostalCode`
- [ ] `shouldCreateParticipantWithRequestedFields`

#### `ParticipantRepositoryTest`
- [ ] `shouldEnforceCpfUniquenessWithinInstitution`
- [ ] `shouldAllowSameCpfAcrossInstitutionsIfContractAllows`
- [ ] `shouldFindParticipantWithinInstitution`
- [ ] `shouldExcludeDeletedParticipantsFromSummary`
- [ ] `shouldApplySummaryProjectionAndPagination`
- [ ] `shouldReturnExpectedCourseNameForParticipantSummary`
- [ ] `shouldAvoidDuplicateSummaryRowsWhenParticipantHasMultipleClasses`

### 4.2 `participant.application`

#### `CreateParticipantHandlerTest`
- [ ] `shouldCreateParticipantInAuthenticatedInstitution`
- [ ] `shouldRejectDuplicateCpfInSameInstitution`
- [ ] `shouldRejectInvalidTenantOrInstitution`
- [ ] `shouldPreserveAllParticipantFields`
- [ ] `shouldNotPersistParticipantWhenValidationFails`

#### `UpdateParticipantHandlerTest`
- [ ] `shouldUpdateExistingParticipantWithValidData`
- [ ] `shouldRejectNonexistentParticipant`
- [ ] `shouldRejectParticipantFromAnotherInstitution`
- [ ] `shouldAllowKeepingOwnCpf`
- [ ] `shouldAllowChangingCpfToUnusedCpf`
- [ ] `shouldRejectCpfAlreadyUsedByAnotherParticipant`
- [ ] `shouldPreserveFieldsNotIncludedInUpdate`
- [ ] `shouldNotPersistChangesWhenValidationFails`

#### `DeleteParticipantHandlerTest`
- [ ] `shouldSetDeletedAtAndDeactivateParticipant`
- [ ] `shouldRejectNonexistentParticipant`
- [ ] `shouldRejectParticipantFromAnotherInstitution`
- [ ] `shouldRejectDeletionWhenTenantValidationFails`
- [ ] `shouldPreserveParticipantDataWhenDeleting`

#### `ParticipantQueryTest`
- [ ] `shouldReturnPagedSummaryForAuthenticatedInstitution`
- [ ] `shouldReturnEmptyPageWhenNoParticipantsExist`
- [ ] `shouldReturnParticipantDetailsWithinInstitution`
- [ ] `shouldRejectParticipantFromAnotherInstitution`
- [ ] `shouldExcludeDeletedParticipants`

### 4.3 `ParticipantController`

#### `ParticipantControllerIT`
- [ ] `shouldCreateParticipantWithContractedStatus`
- [ ] `shouldValidateRequiredFieldsCpfEmailPhoneAndPostalCode`
- [ ] `shouldListParticipantSummaryWithExpectedPageShape`
- [ ] `shouldReturnParticipantDetails`
- [ ] `shouldUpdateParticipantWithExpectedResponseBody`
- [ ] `shouldDeleteParticipantWithExpectedStatus`
- [ ] `shouldRejectUnauthenticatedOrUnauthorizedRequests`
- [ ] `shouldRejectCrossTenantParticipantAccess`

## 5. Módulo `business.instructor`

### 5.1 `instructor.domain` e persistência

#### `InstructorTest`
- [ ] `shouldAssociateInstructorWithUserInstitutionAndCourse`
- [ ] `shouldCreateInstructorAsActive`
- [ ] `shouldPreserveSoftDeleteFieldsWhenUpdatingStatus`

#### `InstructorRepositoryTest`
- [ ] `shouldFindInstructorOnlyWithinInstitution`
- [ ] `shouldListOnlyActiveInstructorsForInstitution`
- [ ] `shouldCheckDuplicateUserWithinInstitution`
- [ ] `shouldNotReturnInstructorFromAnotherInstitution`

### 5.2 `instructor.application`

#### `CreateInstructorHandlerTest`
- [ ] `shouldCreateInstructorForActiveUserAndCourseInSameInstitution`
- [ ] `shouldRejectNonexistentOrInactiveUser`
- [ ] `shouldRejectCourseFromAnotherInstitution`
- [ ] `shouldRejectDuplicateInstructorForSameUser`
- [ ] `shouldNotPersistInstructorWhenValidationFails`

#### `UpdateInstructorHandlerTest`
- [ ] `shouldUpdateInstructorInAuthenticatedInstitution`
- [ ] `shouldRejectNonexistentInstructor`
- [ ] `shouldRejectInstructorFromAnotherInstitution`
- [ ] `shouldChangeOnlyRequestedActiveState`

#### `DeleteInstructorHandlerTest`
- [ ] `shouldDeleteOrDeactivateInstructorAccordingToContract`
- [ ] `shouldRejectNonexistentOrInactiveInstructor`
- [ ] `shouldRejectInstructorFromAnotherInstitution`
- [ ] `shouldRejectDeletionWhenTenantValidationFails`

#### `InstructorQueryTest`
- [x] `shouldListActiveInstructorsFromAuthenticatedInstitution`
- [x] `shouldReturnEmptyListWhenInstitutionHasNoActiveInstructors`
- [ ] `shouldReturnInstructorByIdWithinInstitution`
- [ ] `shouldRejectInstructorFromAnotherInstitution`
- [ ] `shouldMapInstructorResponsesCorrectly`

### 5.3 `InstructorController`

#### `InstructorControllerIT`
- [ ] `shouldCreateInstructorWithContractedStatus`
- [ ] `shouldListInstructorsForAuthorizedRole`
- [ ] `shouldReturnInstructorById`
- [ ] `shouldUpdateInstructorWithValidRequest`
- [ ] `shouldDeleteInstructorWithExpectedStatus`
- [ ] `shouldValidateUpdateRequestBody`
- [ ] `shouldEnforceRoleRestrictionsForEveryEndpoint`

## 6. Módulo `business.courseClass`

### 6.1 `courseClass.domain` e persistência

#### `CourseClassTest`
- [ ] `shouldAssociateInstructorCourseInstitutionAndParticipants`
- [ ] `shouldInitializeActiveStateAndCreationTimestamp`
- [ ] `shouldKeepCourseClassIdConsistentWithInstructorId`

#### `CourseClassRepositoryTest`
- [ ] `shouldListClassesOnlyForAuthenticatedInstitution`
- [ ] `shouldExcludeClassesFromDeletedInstitutions`
- [ ] `shouldFetchInstructorUserCourseAndParticipants`
- [ ] `shouldOrderClassesByInstructorAndCourseName`
- [ ] `shouldDetectActiveClassForCourse`
- [ ] `shouldDetectInstructorCourseAssociation`

### 6.2 `courseClass.application`

#### `CreateCourseClassHandlerTest` **[Existe]**
- [x] `shouldCreateCourseClassWithValidData`
- [x] `shouldRejectCreationWhenInstructorAlreadyLinkedToCourse`
- [x] `shouldRejectCreationWhenCourseDoesNotExist`
- [x] `shouldRejectCreationWhenInstructorDoesNotExist`
- [x] `shouldRejectCreationWhenTenantValidationFails`
- [ ] `shouldRejectCourseOrInstructorFromAnotherInstitution`
- [x] `shouldNotPersistCourseClassWhenValidationFails`

#### `ListAllCourseClassHandlerTest`
- [ ] `shouldListClassesForAuthenticatedInstitution`
- [ ] `shouldMapClassResponseIncludingInstructorAndCourse`
- [ ] `shouldHandleEmptyListAccordingToApiContract`
- [ ] `shouldRejectListingWhenTenantValidationFails`

### 6.3 `CourseClassController`

#### `CourseClassControllerIT`
- [ ] `shouldCreateCourseClassWithContractedStatus`
- [ ] `shouldListClassesForAuthorizedRole`
- [ ] `shouldRejectUnauthenticatedRequests`
- [ ] `shouldRejectInvalidCourseOrInstructorAssociation`

**[Bloqueado]** Não há implementação de consulta individual, atualização ou exclusão de turma.

## 7. Módulo `auth` e segurança compartilhada

### 7.1 `AuthService`

#### `AuthServiceTest` **[Existe]**
- [x] `shouldAuthenticateUserWithValidCredentials`
- [x] `shouldRejectLoginWithInvalidCredentials`
- [x] `shouldRejectLoginWhenUserDoesNotExist`
- [x] `shouldRejectLoginWhenAccountIsExpired`
- [x] `shouldRejectLoginWhenAccountIsLocked`
- [x] `shouldReturnCorrectUserSummaryOnLogin`
- [x] `shouldNotExposePasswordInResponse`
- [x] `shouldRefreshTokensWithValidRefreshToken`
- [x] `shouldRejectAccessTokenUsedAsRefreshToken`
- [x] `shouldRejectExpiredRefreshToken`
- [x] `shouldRejectRefreshTokenWithInvalidSignature`
- [x] `shouldRejectRefreshWhenUserIsDisabled`
- [x] `shouldPreserveUserAndTenantInNewToken`

### 7.2 `JwtService`

#### `JwtServiceTest` **[Existe]**
- [x] `shouldGenerateAccessTokenWithExpectedClaims`
- [x] `shouldGenerateRefreshTokenWithExpectedClaims`
- [x] `shouldExtractUsernameFromToken`
- [x] `shouldExtractInstitutionIdFromToken`
- [x] `shouldValidateTokenSuccessfully`
- [x] `shouldRejectExpiredToken`
- [x] `shouldRejectMalformedToken`
- [x] `shouldRejectTokenWithInvalidSignature`
- [x] `shouldRejectTokenOfIncorrectType`
- [x] `shouldReturnExpirationInSeconds`
- [ ] `shouldRejectNullBlankOrMissingUserDetails`

### 7.3 Redefinição de senha

#### `ResetPasswordServiceTest`
- [ ] `shouldGenerateAndSaveEncodedSixDigitResetToken`
- [ ] `shouldSetResetTokenExpiration`
- [ ] `shouldReplacePreviousResetToken`
- [ ] `shouldSendTokenToRegisteredEmail`
- [ ] `shouldRejectResetForUnknownEmail`
- [ ] `shouldRejectUnknownOrIncorrectToken`
- [ ] `shouldIncrementAttemptsAfterInvalidToken`
- [ ] `shouldRejectExpiredToken`
- [ ] `shouldRejectTokenAfterAttemptLimit`
- [ ] `shouldChangePasswordAndDeleteUsedToken`
- [ ] `shouldRejectReusingCurrentPassword`
- [ ] `shouldRejectPasswordChangeWithoutValidResetToken`
- [ ] `shouldNotSendEmailWhenTokenPersistenceFails`

#### `PasswordResetTokenTest` e `PasswordResetTokenRepositoryTest`
- [ ] `shouldIdentifyExpiredAndUnexpiredToken`
- [ ] `shouldHandleMissingExpirationAccordingToContract`
- [ ] `shouldFindTokenByUserId`
- [ ] `shouldDeleteTokenByUserId`
- [ ] `shouldEnforceOneResetTokenPerUser`

### 7.4 Filtro, contexto e configuração de segurança

#### `JwtAuthenticationFilterTest`
- [ ] `shouldAuthenticateRequestWithValidBearerToken`
- [ ] `shouldSetTenantFromToken`
- [ ] `shouldContinueChainWithoutAuthorizationHeader`
- [ ] `shouldIgnoreHeaderWithoutBearerPrefix`
- [ ] `shouldRejectInvalidExpiredOrMalformedToken`
- [ ] `shouldNotReplaceExistingAuthentication`
- [ ] `shouldClearTenantContextAfterRequest`
- [ ] `shouldClearSecurityContextWhenTokenValidationFails`
- [ ] `shouldNotLeakTenantBetweenRequests`

#### `SecurityConfigIT`
- [ ] `shouldAllowOnlyConfiguredPublicEndpointsWithoutAuthentication`
- [ ] `shouldRequireAuthenticationForProtectedEndpoints`
- [ ] `shouldEnforceEachRoleForEveryProtectedRoute`
- [ ] `shouldUseStatelessSessions`
- [ ] `shouldReturnExpectedUnauthorizedAndForbiddenResponses`

#### `TenantValidationTest`, `TenantContextTest` e `SecurityUtilsTest`
- [ ] `shouldAcceptActiveInstitution`
- [ ] `shouldRejectMissingDeletedOrUnknownInstitution`
- [ ] `shouldSetReadAndClearTenantContext`
- [ ] `shouldReturnNullWhenNoAuthenticatedUserExists`
- [ ] `shouldExposeAuthenticatedUserAndTenantClaims`

#### `GlobalExceptionHandlerTest`
- [ ] `shouldMapBaseExceptionToConfiguredStatusAndBody`
- [ ] `shouldMapUnauthorizedAndForbiddenErrors`
- [ ] `shouldReturnGenericInternalErrorWithoutLeakingDetails`

### 7.5 Controllers e integrações

#### `AuthControllerIT`
- [ ] `shouldLoginAndReturnExpectedTokens`
- [ ] `shouldRefreshTokensWithValidRefreshToken`
- [ ] `shouldReturnExpectedStatusForInvalidCredentials`
- [ ] `shouldValidateRequestBodies`
- [ ] `shouldExposePasswordResetEndpointsAccordingToSecurityPolicy`

#### `EmailServiceTest`
- [ ] `shouldSendResetEmailToExpectedRecipient`
- [ ] `shouldIncludeTheProvidedCode`
- [ ] `shouldPropagateMailDeliveryFailure`

## 8. Módulo `institution.storage`

#### `UploadImageToRF2Test`
- [ ] `shouldUploadNonEmptyFileAndReturnGeneratedKey`
- [ ] `shouldPreserveExpectedFileExtensionAndContentType`
- [ ] `shouldRejectNullOrEmptyFile`
- [ ] `shouldPropagateStorageFailure`

#### `DownloadImageToRF2Test`
- [ ] `shouldGeneratePresignedUrlForExistingKey`
- [ ] `shouldReturnNullWhenKeyIsMissing`
- [ ] `shouldUseExpectedBucketAndExpiration`
- [ ] `shouldPropagatePresignerFailure`

#### `R2ConfigTest`
- [ ] `shouldCreateClientWithConfiguredEndpointAndCredentials`
- [ ] `shouldCreatePresignerWithConfiguredEndpointAndCredentials`

Testes unitários devem usar mocks; integração real com R2 deve ser separada e nunca usar credenciais de produção.

## 9. `certificate` e persistência transversal

### 9.1 `Certificate`

#### `CertificateRepositoryTest` **[Bloqueado parcialmente]**
- [ ] `shouldEnforceUniqueCertificateHash`
- [ ] `shouldEnforceUniqueCourseAndParticipantPair`
- [ ] `shouldRequireCourseInstitutionInstructorAndParticipant`
- [ ] `shouldPersistCertificateDatesAndRelations`
- [ ] `shouldRejectRelationsAcrossDifferentInstitutions`

A entidade existe, mas não foram localizados repositório, serviço ou controller de emissão/autenticação de certificados. Testes de emissão, revogação, validação pública ou blockchain aguardam implementação e definição de regras. `CertificateAuthentication` está comentada e não é uma entidade ativa.

### 9.2 `BaseEntity`

#### `BaseEntityTest`
- [ ] `shouldSetCreatedAtOnPersist`
- [ ] `shouldSetUpdatedAtOnUpdate`
- [ ] `shouldNotOverwriteCreatedAtOnUpdate`
- [ ] `shouldKeepDeletedAtOptional`

## 10. Pendências de contrato e riscos encontrados

1. **Isolamento multi-tenant:** handlers de instrutor usam buscas por ID sem filtrar instituição; `updateinstitution` valida o tenant, mas busca por CNPJ sem comparar o ID do tenant. Testes cross-tenant são critérios de segurança.
2. **Autorização:** a busca não encontrou `@EnableMethodSecurity`, apesar do uso de `@PreAuthorize`. Também há anotações com `hasRole` recebendo mais de um papel. Testes de integração HTTP devem confirmar as permissões efetivas.
3. **Curso:** a atualização pode rejeitar uma alteração que mantenha o nome atual; a verificação de duplicidade deve diferenciar o próprio curso de outro curso com o mesmo nome.
4. **Participante:** a atualização trata CPF não encontrado como `AlreadyExistsException`, podendo impedir trocar para um CPF livre. A controller declara resposta de participante, mas atualmente constrói resposta sem body.
5. **Cadastro de instituição:** a controller não aplica `@Valid` ao request e o handler confere somente o comprimento do CNPJ. A reativação retorna antes de criar usuário/assinatura; o fluxo também calcula datas da assinatura e depois as grava como `null`.
6. **Redefinição de senha:** `newPassword` valida o token, mas não exige evidência de que `tokenValidation` foi executado. O serviço define validade de 5 minutos, enquanto o e-mail informa 10; a regra de tentativas também precisa ser definida.
7. **Respostas HTTP:** criação de curso, instrutor, turma e participante retorna `200` atualmente. Definir se o contrato esperado é `200` ou `201` antes de fixar as expectativas dos testes.
8. **Listagens vazias:** o checklist existente espera que a listagem de cursos sem resultados lance erro, mas o handler retorna lista vazia. Definir um contrato consistente também para a listagem de turmas.

## 11. Cobertura existente localizada

Foram encontradas 14 classes de teste em `src/test`: testes de autenticação e JWT, handlers de usuário e curso, criação de turma e listagem de instrutores. Não foram localizados testes de controllers, repositórios, redefinição de senha, instituição, planos, features ou participantes.

Esta matriz é uma análise estática. A presença de um teste não comprova que ele compila ou passa; execute a suíte e registre os resultados antes de marcar os itens como aprovados.