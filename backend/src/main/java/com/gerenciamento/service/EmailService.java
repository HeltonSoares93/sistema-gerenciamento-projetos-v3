package com.gerenciamento.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;
    
    public void enviarEmailAtivacao(String destinatario, String nome, String token) {
        String linkAtivacao = frontendUrl + "/ativar/" + token;
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(destinatario);
        message.setSubject("Ative sua conta - Sistema de Gerenciamento de Projetos");
        message.setText(
            "Olá " + nome + ",\n\n" +
            "Você foi cadastrado no Sistema de Gerenciamento de Projetos.\n\n" +
            "Para ativar sua conta e definir sua senha, clique no link abaixo:\n\n" +
            linkAtivacao + "\n\n" +
            "Este link é válido por 48 horas.\n\n" +
            "Se você não solicitou este cadastro, ignore este email.\n\n" +
            "Atenciosamente,\n" +
            "Equipe de Gerenciamento de Projetos"
        );
        
        mailSender.send(message);
    }
    
    public void enviarEmailRecuperacaoSenha(String destinatario, String nome, String token) {
        String linkRecuperacao = frontendUrl + "/recuperar/" + token;
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(destinatario);
        message.setSubject("Recuperação de Senha - Sistema de Gerenciamento de Projetos");
        message.setText(
            "Olá " + nome + ",\n\n" +
            "Recebemos uma solicitação para recuperação de senha da sua conta.\n\n" +
            "Para redefinir sua senha, clique no link abaixo:\n\n" +
            linkRecuperacao + "\n\n" +
            "Este link é válido por 24 horas.\n\n" +
            "Se você não solicitou esta recuperação, ignore este email ou entre em contato com o administrador.\n\n" +
            "Atenciosamente,\n" +
            "Equipe de Gerenciamento de Projetos"
        );
        
        mailSender.send(message);
    }
    
    public void enviarEmailSenhaAlterada(String destinatario, String nome) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(destinatario);
        message.setSubject("Senha Alterada - Sistema de Gerenciamento de Projetos");
        message.setText(
            "Olá " + nome + ",\n\n" +
            "Sua senha foi alterada com sucesso.\n\n" +
            "Se você não realizou esta alteração, entre em contato com o administrador imediatamente.\n\n" +
            "Atenciosamente,\n" +
            "Equipe de Gerenciamento de Projetos"
        );
        
        mailSender.send(message);
    }
    
    public void enviarEmailContaBloqueada(String destinatario, String nome) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(destinatario);
        message.setSubject("Conta Bloqueada - Sistema de Gerenciamento de Projetos");
        message.setText(
            "Olá " + nome + ",\n\n" +
            "Sua conta no Sistema de Gerenciamento de Projetos foi bloqueada pelo administrador.\n\n" +
            "Se você acredita que isto foi um erro, entre em contato com o administrador.\n\n" +
            "Atenciosamente,\n" +
            "Equipe de Gerenciamento de Projetos"
        );
        
        mailSender.send(message);
    }
    
    public void enviarEmailContaAtivada(String destinatario, String nome) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(destinatario);
        message.setSubject("Conta Ativada - Sistema de Gerenciamento de Projetos");
        message.setText(
            "Olá " + nome + ",\n\n" +
            "Sua conta no Sistema de Gerenciamento de Projetos foi ativada pelo administrador.\n\n" +
            "Você já pode acessar o sistema normalmente.\n\n" +
            "Atenciosamente,\n" +
            "Equipe de Gerenciamento de Projetos"
        );
        
        mailSender.send(message);
    }
}
