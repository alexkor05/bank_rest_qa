package api.logingextension;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class LogingExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(LogingExtension.class.getName()));
        store.put("name", "Alex");
        System.out.println("start test " + context.getDisplayName());
        System.out.println("Store: " + store.get("name"));

    }


    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(LogingExtension.class.getName()));

        System.out.println("end test " + context.getDisplayName());
        System.out.println("Store: " + store.get("name"));
        System.out.println(context.getTestMethod().get().getName());


    }




}
