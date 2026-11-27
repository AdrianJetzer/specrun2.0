package ch.shiftboard;

import org.apache.jasper.runtime.JspFactoryImpl;
import org.apache.tomcat.InstanceManager;
import org.apache.tomcat.SimpleInstanceManager;
import org.eclipse.jetty.jsp.JettyJspServlet;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import javax.servlet.jsp.JspFactory;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JspSupport {
    private JspSupport() {
    }

    public static void enable(ServletContextHandler context, Path webappDir) throws IOException {
        Path scratch = Files.createTempDirectory("shiftboard-jsp");
        context.setAttribute("javax.servlet.context.tempdir", scratch.toFile());

        JspFactory.setDefaultFactory(new JspFactoryImpl());

        ClassLoader jspClassLoader = new URLClassLoader(new URL[0], Main.class.getClassLoader());
        context.setClassLoader(jspClassLoader);

        context.addBean(new EmbeddedJspStarter(context));

        ServletHolder jsp = new ServletHolder("jsp", JettyJspServlet.class);
        jsp.setInitOrder(0);
        jsp.setInitParameter("scratchdir", scratch.toString());
        jsp.setInitParameter("logVerbosityLevel", "WARN");
        jsp.setInitParameter("fork", "false");
        jsp.setInitParameter("xpoweredBy", "false");
        jsp.setInitParameter("compilerTargetVM", "1.8");
        jsp.setInitParameter("compilerSourceVM", "1.8");
        jsp.setInitParameter("keepgenerated", "false");
        context.addServlet(jsp, "*.jsp");

        context.setAttribute(InstanceManager.class.getName(), new SimpleInstanceManager());

        ServletHolder defaultServlet = new ServletHolder("default", DefaultServlet.class);
        defaultServlet.setInitParameter("resourceBase", webappDir.toUri().toString());
        defaultServlet.setInitParameter("dirAllowed", "false");
        context.addServlet(defaultServlet, "/");
    }
}
