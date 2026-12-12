//package com.sistaaa.erp;
//
//import com.sistaaa.erp.controller.BomController;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.MvcResult;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//
//// 👇 只需要这一个注解，自动拥有MockMvc，专门测接口+全局异常
//// 括号里填入你的 Controller 类
//
//@AutoConfigureMockMvc
//public class ControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc; // 现在可以正常注入了！
//
//    @Test
//    void testGlobalException() throws Exception {
//        // 构造无ID的参数，触发异常
//        String json = """
//            {"bomName":"测试BOM"}
//        """;
//
//        MvcResult result = mockMvc.perform(
//                post("/bom/update") // 你的接口地址
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(json)
//        ).andReturn();
//
//        // 打印返回结果，查看全局异常是否生效
//        String response = result.getResponse().getContentAsString();
//        System.out.println("接口返回：" + response);
//    }
//}