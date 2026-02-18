package com.gerenciamento.config;

import com.gerenciamento.entity.PerfilUsuario;
import com.gerenciamento.entity.Usuario;
import com.gerenciamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Verifica se já existe algum usuário
        if (usuarioRepository.count() == 0) {
            System.out.println("Inicializando dados de teste...");
            
            // Criar SUPER_ADMIN
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail("admin@empresa.com");
            admin.setTelefone("(11) 99999-9999");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setPerfil(PerfilUsuario.SUPER_ADMIN);
            admin.setAtivo(true);
            admin.setPrimeiroAcesso(false);
            usuarioRepository.save(admin);
            System.out.println("SUPER_ADMIN criado: admin@empresa.com / admin123");

            // Criar usuários de teste
            criarUsuario("João Silva", "joao.silva@email.com", "(11) 98765-4321");
            criarUsuario("Maria Santos", "maria.santos@email.com", "(11) 91234-5678");
            criarUsuario("Pedro Oliveira", "pedro.oliveira@email.com", "(21) 99876-5432");
            criarUsuario("Ana Costa", "ana.costa@email.com", "(21) 98765-1234");
            criarUsuario("Carlos Pereira", "carlos.pereira@email.com", "(31) 99999-8888");
            
            System.out.println("Dados de teste inicializados com sucesso!");
        }
    }
    
    private void criarUsuario(String nome, String email, String telefone) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setTelefone(telefone);
        usuario.setSenha(passwordEncoder.encode("admin123"));
        usuario.setPerfil(PerfilUsuario.USUARIO);
        usuario.setAtivo(true);
        usuario.setPrimeiroAcesso(false);
        usuarioRepository.save(usuario);
        System.out.println("Usuário criado: " + email);
    }
}
