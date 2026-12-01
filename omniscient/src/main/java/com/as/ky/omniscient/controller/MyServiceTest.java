package com.as.ky.omniscient.controller;

import com.as.ky.omniscient.common.utils.dataUtils.StrUtils;
import com.as.ky.omniscient.entity.DTO.busi.UserLoginDTO;
import com.as.ky.omniscient.entity.DTO.sys.SysUserDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.hasText;

/**
 * @ClassName MyServiceTest
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/30
 * @Version 1.0
 */
@Slf4j
public class MyServiceTest {

    @Test
    public void test() {
        this.strHandle();   // 字符串处理
        this.dataHandle();  // 日期处理
//        this.userConver();
        this.mergeLists();
    }

    private void strHandle(){
        log.info("hasText(null) ==> {}", hasText(null));
        log.info("hasText(\"\") ==> {}", hasText(""));
        log.info("hasText(\"  \") ==> {}", hasText("  "));
        log.info("hasText(\"null\") ==> {}", hasText("null"));
        log.info("hasText(\"123\") ==> {}", hasText("123"));
        String birthDate = StrUtils.getBirthDate("372919199509116910");
        log.info("时间戳 ==> {}", birthDate);
        log.info("时间戳转换结果 ==> {}", LocalDate.parse(birthDate));
        String xmlString = "<p>P标签<sub>sub标签</sub>无标签<sub>123456</sub></P>";
        String result = StrUtils.removeXmlTags(xmlString);
        log.info("数据处理前 {}", xmlString);
        log.info("数据处理后 {}", result);
    }

    private void dataHandle(){
        Date date = new Date();
        Date nowDate = new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 72);
        int rd = date.compareTo(nowDate);
        Date endDate = rd < 0 ? date : nowDate;
        log.info("两个日期比大小，取值较小的一个 ==> {}", endDate);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, 3);
        log.info("Date日期加三天 ==> {}", calendar.getTime());
    }

//    private List<SysUserDTO> userConver(){
//        List<SysUserDTO> userDTOS = new ArrayList<>();
//        userDTOS.add(new SysUserDTO("zhangsan", "12345678"));
//        List<UserLoginDTO> loginDTOS = new ArrayList<>();
//        loginDTOS.add(new UserLoginDTO());
//        userDTOS = Optional.ofNullable(loginDTOS)
//                .orElse(Collections.emptyList())
//                .stream()
//                .map(e -> new SysUserDTO(e.getLoginName(), e.getPassword()))
//                .collect(Collectors.toList());
//        return userDTOS;
//    }

    private List<SysUserDTO> mergeLists(){
        List<SysUserDTO> userList1 = new ArrayList<>();
        List<SysUserDTO> userList2 = new ArrayList<>();
        Map<String, SysUserDTO> resultMap = new HashMap<>();
        userList2.forEach(data -> resultMap.put(String.valueOf(data.getUserId()), data));
        return userList1.stream()
                .map(d -> {
                    SysUserDTO dto = resultMap.get(d.getUserId());
                    if(dto != null){
                        d.setLoginName(dto.getLoginName());
                        d.setPhone(dto.getPhone());
                        d.setIdCard(dto.getIdCard());
                        d.setEmail(dto.getEmail());
                    }
                    return d;
                }).collect(Collectors.toList());
    }




}
