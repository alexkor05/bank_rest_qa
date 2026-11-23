package api.logingextension;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import api.test.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;

//@ExtendWith(LogingExtension.class)
public class MyTest extends BaseApiTest {
//
//    @RegisterExtension
//    CleanExtension cleanExtension = new CleanExtension();

    @Test

    public void test1(){
//        System.out.println("admin id: " + adminExtension.getAdminId());
//        System.out.println("token: " + adminExtension.getAccessToken());

        String s = "1234123412341212";
        System.out.println("**** **** **** " + s.substring(12));

//        System.out.println("Prop: " + Config.get("admin.testEmail"));
//        System.out.println("Prop: " + Config.get("admin.testPassword"));

    }
}
