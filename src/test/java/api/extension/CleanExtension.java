package api.extension;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.ArrayList;
import java.util.List;

public class CleanExtension implements BeforeEachCallback, AfterEachCallback {
    private List<Long> usersToDelete = new ArrayList<>();

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {

    }


    @Override
    public void afterEach(ExtensionContext context) throws Exception {

    }
    
}
