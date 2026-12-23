package ec.edu.uteq.gastos.config;

import ec.edu.uteq.gastos.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** DA-02: el registro público solo crea usuarios, por eso el primer administrador se crea al arrancar. */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminProperties adminProperties;
    private final UsuarioService usuarioService;

    public DataInitializer(AdminProperties adminProperties, UsuarioService usuarioService) {
        this.adminProperties = adminProperties;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!adminProperties.estaCompleta()) {
            LOG.warn("No se creó el administrador inicial: faltan ADMIN_CORREO o ADMIN_PASSWORD");
            return;
        }
        if (usuarioService.crearAdministradorInicial(adminProperties.correo(), adminProperties.contrasena())) {
            LOG.info("Administrador inicial creado");
        }
    }
}
