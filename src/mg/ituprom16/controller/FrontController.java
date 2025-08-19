package mg.ituprom16.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.ituprom16.utils.Mapping;
import mg.ituprom16.utils.ModelAndView;

public class FrontController extends HttpServlet {

    private String packageSource;
    private List<Class<?>> lsController;
    private HashMap<String, Mapping> listeMapping;

    @Override
    public void init() throws ServletException {
        try {
            this.packageSource = this.getInitParameter("package-source");
            getControllers();
        } catch (NullPointerException e) {
            throw new ServletException("Package source not found", e);
        } catch (Exception e) {
            throw new ServletException("Error initializing FrontController", e);
        }
    }

    public void getControllers() throws Exception {
        String classpath = getServletContext().getResource(this.packageSource).getPath();
        PackageUtils packageUtils = new PackageUtils();
        this.lsController = packageUtils.getClassesByAnnotation(classpath, mg.ituprom16.annotation.Controller.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    public void processRequest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PrintWriter writer = resp.getWriter();
        this.listeMapping = new HashMap<>();

        String[] path = req.getRequestURI().split("/");
        String url = "/" + path[path.length - 1].trim();

        if (path.length < 3) {
            url = "/";
        }

        try {
            PackageUtils packageUtils = new PackageUtils();
            packageUtils.scan_all_url(lsController, listeMapping, url.trim());

            if (listeMapping.isEmpty()) {
                throw new IllegalArgumentException("URL NOT FOUND");
            }

            for (Map.Entry<String, Mapping> hashEntry : listeMapping.entrySet()) {
                Mapping mapping = hashEntry.getValue();
                Class<?> myClass = Class.forName(mapping.getClassName());
                Object myObject = myClass.getDeclaredConstructor().newInstance();
                Method myMethod = myClass.getDeclaredMethod(mapping.getMethodName());

                Object result = myMethod.invoke(myObject);

                if (result instanceof String) {
                    writer.write("Value of url: " + result + "\n");
                } else if (result instanceof ModelAndView) {
                    ModelAndView modelAndView = (ModelAndView) result;
                    HashMap<String, Object> data = modelAndView.getData();
                    RequestDispatcher dispatcher = req.getRequestDispatcher(modelAndView.getUrl());
                    Set<String> keySet = data.keySet();
                    for (String keyString : keySet) {
                        req.setAttribute(keyString, data.get(keyString));
                    }
                    dispatcher.forward(req, resp);
                } else {
                    throw new ServletException("TYPE NOT RECOGNIZED");
                }
            }
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException |
                InstantiationException | IllegalArgumentException | SecurityException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal Server Error: " + e.getMessage());
        } catch (InvocationTargetException e) {
            Throwable targetException = e.getTargetException();
            if (targetException instanceof IllegalArgumentException) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Bad Request: " + targetException.getMessage());
            } else {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Internal Server Error: " + targetException.getMessage());
            }
        }
        catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal Server Error: " + e.getMessage());
        }
    }
}
