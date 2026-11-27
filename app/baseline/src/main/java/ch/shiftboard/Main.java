package ch.shiftboard;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import java.nio.file.Path;
import java.util.logging.Logger;

public final class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        int port = AppConfig.port();
        Db.init(AppConfig.dbPath());
        Path webapp = WebappResources.extract();

        Server server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(port);
        server.addConnector(connector);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setResourceBase(webapp.toUri().toString());
        JspSupport.enable(context, webapp);

        context.addServlet(new ServletHolder(new HealthServlet()), "/health");
        context.addServlet(new ServletHolder(new LoginServlet()), "/login");
        context.addServlet(new ServletHolder(new LoginServlet()), "/logout");
        context.addServlet(new ServletHolder(new DashboardServlet()), "/dashboard");
        context.addServlet(new ServletHolder(new ShiftPageServlet()), "/shifts/*");
        context.addServlet(new ServletHolder(new UsersPageServlet()), "/users/*");
        context.addServlet(new ServletHolder(new ApiServlet()), "/api/*");

        server.setHandler(context);
        server.start();

        LOG.info("Shiftboard listening on http://localhost:" + port);
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    server.stop();
                } catch (Exception e) {
                    LOG.warning("Stopping server failed: " + e.getMessage());
                } finally {
                    Db.close();
                }
            }
        }));

        server.join();
    }
}
