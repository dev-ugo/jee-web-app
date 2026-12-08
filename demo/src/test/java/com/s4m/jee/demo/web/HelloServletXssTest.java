package com.s4m.jee.demo.web;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Standalone XSS regression test for {@link HelloServlet}; requires only the Servlet API.
 */
public class HelloServletXssTest {

    /**
     * Creates the XSS regression test runner.
     */
    public HelloServletXssTest() {
    }

    /**
     * Runs reflected-XSS encoding assertions for both GET and POST requests.
     *
     * @param args unused CLI arguments
     * @throws Exception if servlet invocation fails
     */
    public static void main(String[] args) throws Exception {
        for (boolean post : new boolean[] {false, true}) {
            verifyResponse(post, "<script>alert(\"XSS\")</script>&'e",
                    "&lt;script&gt;alert(&quot;XSS&quot;)&lt;/script&gt;&amp;&#39;e");
            verifyResponse(post, "alice@example.com", "alice@example.com");
            verifyResponse(post, null, null);
        }
        System.out.println("OK: HelloServlet XSS tests passed (GET and POST).");
    }

    private static void verifyResponse(boolean post, String input, String expected) throws Exception {
        StringWriter body = new StringWriter();
        String[] contentType = {null};
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HelloServletXssTest.class.getClassLoader(), new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> {
                    if ("getParameter".equals(method.getName())) {
                        return input;
                    }
                    if ("getParameterValues".equals(method.getName())) {
                        return input == null ? null : new String[] {input, input};
                    }
                    throw new AssertionError("Unexpected request call: " + method.getName());
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HelloServletXssTest.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("setContentType".equals(method.getName())) {
                        contentType[0] = (String) args[0];
                        return null;
                    }
                    if ("getWriter".equals(method.getName())) {
                        if (!"text/html;charset=UTF-8".equals(contentType[0])) {
                            throw new AssertionError("UTF-8 HTML content type must be set before opening writer");
                        }
                        return new PrintWriter(body);
                    }
                    throw new AssertionError("Unexpected response call: " + method.getName());
                });
        HelloServlet servlet = new HelloServlet();
        if (post) {
            servlet.doPost(request, response);
        } else {
            servlet.doGet(request, response);
        }
        String html = body.toString();
        if (expected != null) {
            if (!html.contains("Email parameter value: " + expected)
                    || html.split(Pattern.quote("<li>" + expected + "</li>"), -1).length != 4) {
                throw new AssertionError("Every submitted value must be HTML encoded: " + html);
            }
        } else if (html.contains("<li>") || html.contains("Email parameter value:")) {
            throw new AssertionError("Missing parameters must not produce output values");
        }
    }
}
