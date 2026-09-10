package com.example.demo.controller;

import com.example.demo.dto.Student;
import com.example.demo.util.StudentExcelExport;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ChenPi
 * @since 2026/01/09 10:49
 */
@RestController
@RequestMapping("/demo")
@Slf4j
@RequiredArgsConstructor
public class DemoController {

    private final StringRedisTemplate stringRedisTemplate;

    @GetMapping("/{id}")
    public String hasLock(@PathVariable("id") String id) {
        String lockKey = "redis_lock_key:" + id;
        Boolean hasKey = stringRedisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(hasKey)) {
            log.info("锁存在，可进行操作");
            return "锁存在，可进行操作";
        } else {
            log.info("锁不存在，禁止操作");
            return "锁不存在，禁止操作";
        }
    }

    @GetMapping("/exportStudent")
    public void export(HttpServletResponse response) throws Exception {

        List<Student> students = new ArrayList<>();

        Student s = new Student();
        s.setStudentId("20260001");
        s.setName("张三");
        s.setGender("男");
        s.setAge(18);
        s.setClassName("高三1班");
        s.setPhone("13800000000");
        s.setAddress("北京市海淀区");
        s.setPhotoUrl("1.jpg");

        Student s2 = new Student();
        s2.setStudentId("20260002");
        s2.setName("李四");
        s2.setGender("男");
        s2.setAge(18);
        s2.setClassName("高三2班");
        s2.setPhone("13800000000");
        s2.setAddress("北京市海淀区");
        s2.setPhotoUrl("5.jpg");

        students.add(s);
        students.add(s2);

        Workbook workbook = StudentExcelExport.export2(students);

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment;filename=students.xls");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // @Scheduled(cron = "0/5 * * * * ?")
    public void removeLock() {
        System.out.println("定时任务执行中...");
    }
}
