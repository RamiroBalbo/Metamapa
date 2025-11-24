package org.example.orquestador.utils;

import org.springframework.beans.factory.annotation.Value;
import org.example.orquestador.models.dto.RegistroAdminDTO;
import org.example.orquestador.models.entities.Usuario.Rol;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.services.ILoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InicializadorAdmin implements CommandLineRunner { //maneja la logica de primer administrador, debido a que se necesita a uno para registrar a los demas

    private static final Logger logger = LoggerFactory.getLogger(InicializadorAdmin.class);

    @Value("${admin.username:not_set}")
    private String defaultAdminUsername;

    @Value("${admin.password:not_set}")
    private String defaultAdminPassword;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ILoginService loginService;

    @Override
    public void run(String... args) throws Exception {
        if(!usuarioRepository.existsByRol(Rol.ADMINISTRADOR)){
            if("not_set".equals(defaultAdminUsername) || "not_set".equals(defaultAdminPassword)){
                logger.error("Variables de bootstrap no seteadas");
                return;
            }
            logger.warn("-Creando administrador inicial-");
            RegistroAdminDTO admin=new RegistroAdminDTO();
            admin.setUsername(defaultAdminUsername);
            admin.setPassword(defaultAdminPassword);

            try{
                loginService.registroAdminApi(admin,true);
                logger.info("Admin inicial creado exitosamente");
            }catch(Exception e){
                logger.error("Error al crear administrador inicial");
            }
        }
    }
}
