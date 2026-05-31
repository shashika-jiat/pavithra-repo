package lk.jiat.slsmartfashion;

import org.apache.catalina.Context;
import org.apache.catalina.loader.WebappLoader;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.catalina.core.StandardContext;

import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Context ctx = tomcat.addWebapp("/slsmartfashion", webappDir);

        String classesDir = new File("target/classes").getAbsolutePath();
        StandardRoot root = new StandardRoot(ctx);
        root.addPreResources(new DirResourceSet(root, "/WEB-INF/classes", classesDir, "/"));
        ctx.setResources(root);

        // Fix ClassCastException: cast to StandardContext to access setDelegate()
        // delegate=true forces webapp classloader to use parent classloader first,
        // ensuring all classes are loaded by ONE classloader only
        if (ctx instanceof StandardContext) {
            ((StandardContext) ctx).setDelegate(true);
        }

        tomcat.start();
        System.out.println("SL Smart Fashion running at: http://localhost:8080/slsmartfashion");
        tomcat.getServer().await();
    }
}
