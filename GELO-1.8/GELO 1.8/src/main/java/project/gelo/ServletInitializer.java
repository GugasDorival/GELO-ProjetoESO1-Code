package project.gelo;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Necessária porque o projeto passou a ser empacotado como WAR
 * (o front-end agora fica em src/main/webapp).
 *
 * Quando o GELO roda pelo "mvn spring-boot:run" ou pelo VS Code, quem inicia
 * a aplicação continua sendo o método main de GeloApplication. Esta classe só
 * é usada se o arquivo .war for implantado em um Tomcat externo.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(GeloApplication.class);
    }
}
