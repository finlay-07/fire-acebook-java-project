package com.makersacademy.acebook.feature;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

//This is a helper so that you don't have to rewrite the browser set-up for each test where you need it
//Helpers are very common when writing full-stack web applications, whether for tests or other parts of the app.
//Observe where it is currently used and how, and see if you can make further use of it in other places.

/* CHALLENGE: If you want to challenge yourself, maybe have a think throughout
 the project as to whether other parts of the code could be abstracted into reusable helpers.
 */

public class BrowserHelper {
    private final Playwright playwright;
    private final Browser browser;
    private final Page page;
    private final int port;

    public BrowserHelper(int port) {
        this.port = port;
        this.playwright = Playwright.create();
        this.browser = playwright.chromium().launch();
        this.page = browser.newPage();
    }

    public Page page() {
        return page;
    }

    public void visit(String path) {
        page.navigate(url(path));
    }

    public String url(String path) {
        return "http://localhost:" + port + path;
    }

    public void close() {
        browser.close();
        playwright.close();
    }
}
