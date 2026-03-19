package cn.caep.jiuyuanreportkeywordfiltersearch;


import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.BCryptUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class JiuYuanReportKeyWordFilterSearchApplicationTests {

    private BCryptUtil bCryptUtil = new BCryptUtil();

    @Test
    public void testEncrypt() {
        String password = "123456";
        String Account = "w1234567789";
        System.out.println(bCryptUtil.encode(password));
        System.out.println(bCryptUtil.encode(Account));

    }

}
