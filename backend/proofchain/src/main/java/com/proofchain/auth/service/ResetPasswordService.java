package com.proofchain.auth.service;

import com.proofchain.auth.Entity.PasswordResetToken;
import com.proofchain.auth.dtos.NewPasswordDto;
import com.proofchain.auth.repository.PasswordResetTokenRepository;
import com.proofchain.shared.exception.InvalidTokenExceptions;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.PasswordExceptions;
import com.proofchain.shared.exception.ResendTokenException;
import com.proofchain.shared.exception.messages.PasswordMessages;
import com.proofchain.shared.exception.messages.TokenMessages;
import com.proofchain.shared.exception.messages.UserMessage;
import com.proofchain.shared.util.EmailService;
import com.proofchain.user.applications.command.TokenValidationCommand;
import com.proofchain.user.domain.model.User;
import com.proofchain.user.infrastructure.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@AllArgsConstructor
//@NoArgsConstructor
public class ResetPasswordService {

    private  final UserRepository userRepository;
    private  final PasswordEncoder passwordEncoder;
    private  final PasswordResetTokenRepository passwordResetRepository;
    private  final EmailService emailService;


    @Transactional
    public void resetPassword(String email) {

        /*
        =====================================
        BUSCA O USUÁRIO PELO E-MAIL INFORMADO
        =====================================
         */

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new NotFoundException(UserMessage.USER_NOT_FOUND);
        }

        User user = userOptional.get();

        /*
        ==================================
        DELETAR TOKEN ANTERIOR SE EXISTIR
        ==================================
         */
        // ATENÇÃO: aqui buscamos pelo ID do usuário (e não pelo ID do registro de token),
        // pois um usuário pode ter ou não um token de reset já gerado anteriormente.

        PasswordResetToken resetToken = passwordResetRepository.findByUser_Id(user.getId())
                .orElseGet(PasswordResetToken::new);

        /*
        ==============================================
        VALIDAR O TEMPO FALTANTE PARA REENVIO DE TOKEN
        ==============================================
         */
        if(resetToken.getLastSendAt() != null){
            Instant now = Instant.now();
            Instant resendAt = resetToken.getLastSendAt().plusSeconds(180);
            if (Instant.now().isBefore(resendAt)) {
                Long resentTime = Math.max(1L, Duration.between(now, resendAt).getSeconds());
                throw new ResendTokenException(TokenMessages.LAST_TIME, resentTime);
            }
            resetToken.setLastSendAt(null);
            passwordResetRepository.save(resetToken);
        }

        /*
        ==================================
        GERAR TOKEN ALEATÓRIO DE 6 DÍGITOS
        ==================================
         */
        String token = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        /*
        ===============================================================================
        GRAVAR TOKEN E SENHA CRIPTOGRAFADA NO BANCO DE DADOS COM VALIDADE DE 5 MINUTOS
        ===============================================================================
         */
        resetToken.setUser(user);
        resetToken.setPassword(null);
        resetToken.setToken(passwordEncoder.encode(token));
        resetToken.setAttempts(0);
        resetToken.setLastSendAt(Instant.now());
        resetToken.setExpirationDate(Instant.now().plus(5, ChronoUnit.MINUTES));

        passwordResetRepository.save(resetToken);

        /*
        ======================================
        ENVIAR E-MAIL COM TOKEN PARA O USUÁRIO
        =======================================
         */
         emailService.sendEmail(user.getEmail(), token);
    }

       /*
       ======================================
        VALIDAR CÓDIGO ENVIADO
       =======================================
        */

        public void tokenValidation(TokenValidationCommand command){

        /*
        ====================================
        BUSCAR USUÁRIO PELO E-MAIL INFORMADO
        ====================================
         */

        Optional<User> userOptional = userRepository.findByEmail(command.getEmail());
        if(userOptional.isEmpty()) {
            throw new NotFoundException(UserMessage.USER_NOT_FOUND);
        }

        /*
        ====================================
        BUSCAR TOKEN PARA VERIFICAÇÃO POR ID
        ====================================
         */
        Optional<PasswordResetToken> passwordResetTokenOptional = passwordResetRepository.findByUser_Id(userOptional.get().getId());
        if(passwordResetTokenOptional.isEmpty()) {
            throw new NotFoundException(UserMessage.USER_NOT_FOUND);
        }

        PasswordResetToken resetToken = passwordResetTokenOptional.get();

        /*
        ========================================================
        VALIDAR QUANTIDADE DE TENTATIVAS DE CONFIRMAÇÃO DO TOKEN
        ========================================================
         */

        if (passwordResetTokenOptional.get().getAttempts() > 2){
            throw new InvalidTokenExceptions(TokenMessages.ATTEMPT_EXCEDED);
        }

        /*
        ===================
        VALIDAÇÃO DO TOKEN
        ===================
         */
        if(!passwordEncoder.matches(command.getToken(), passwordResetTokenOptional.get().getToken())){
            resetToken.setAttempts(passwordResetTokenOptional.get().getAttempts()+1);
            passwordResetRepository.save(resetToken);
            throw new InvalidTokenExceptions(TokenMessages.INVALID_TOKEN);
        }

        /*
        ==========================
        VALIDAÇÃO SE TOKEN EXPIROU
        ==========================
         */

        if(passwordResetTokenOptional.get().getExpirationDate().isBefore(Instant.now())){
            resetToken.setAttempts(passwordResetTokenOptional.get().getAttempts()+1);
            passwordResetRepository.save(resetToken);
            throw new InvalidTokenExceptions(TokenMessages.TOKEN_EXPIRED);
        }
    }

    @Transactional
    public void newPassword(NewPasswordDto newPassword) {
        String rawPassword = newPassword.password();
        String encodedPassword = passwordEncoder.encode(newPassword.password());
        /*
        ============================
        PESQUISA USUÁRIO PELO E-MAIL
        ============================
         */
        Optional<User> userOptional = userRepository.findByEmail(newPassword.email());
        if(userOptional.isEmpty()) {
            throw new NotFoundException(UserMessage.USER_NOT_FOUND);
        }

        User user = userOptional.get();

        /*
        ============================
        PESQUISA USUÁRIO PELO E-MAIL
        ============================
         */
        Optional<PasswordResetToken> passwordResetTokenOptional = passwordResetRepository.findByUser_Id(user.getId());
        if(passwordResetTokenOptional.isEmpty()) {
            throw new NotFoundException(UserMessage.USER_NOT_FOUND);
        }

        PasswordResetToken resetToken = passwordResetTokenOptional.get();

        /*
        ======================================
        VALIDA SE TOKEN E VÁLIDO E NÃO EXPIROU
        ======================================
         */

        if(!passwordEncoder.matches(newPassword.token(), resetToken.getToken())){
            throw new InvalidTokenExceptions(TokenMessages.INVALID_TOKEN);
        }

        if(resetToken.getExpirationDate().isBefore(Instant.now())){
            throw new InvalidTokenExceptions(TokenMessages.TOKEN_EXPIRED);
        }

        /*
        ==============================================
        VERIFICA SE A NOVA SENHA É IGUAL A SENHA ATUAL
        ===============================================
         */
        if(passwordEncoder.matches(rawPassword, user.getPassword())){
            throw new PasswordExceptions(PasswordMessages.PASSWORD_ALREADY_EXIST);
        }

        /*
        ============================================================
        ATUALIZA USUÁRIO COM A SENHA NOVA E REMOVE O TOKEN UTILIZADO
        =============================================================
         */

        user.setPassword(encodedPassword);
        userRepository.save(user);
        resetToken.setLastSendAt(null);
        passwordResetRepository.save(resetToken);
        passwordResetRepository.deleteByUser_Id(user.getId());
    }
}
