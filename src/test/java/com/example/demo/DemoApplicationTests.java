package com.example.demo;

import com.example.demo.dto.StockDetailKeyVo;
import com.example.demo.dto.Student;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@SpringBootTest
class DemoApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    public void blockedTest() {

        Thread a = new Thread(new Runnable() {
            @Override
            public void run() {
                testMethod();
            }
        }, "a");
        Thread b = new Thread(new Runnable() {
            @Override
            public void run() {
                testMethod();
            }
        }, "b");

        a.start();
        b.start();
        System.out.println(a.getName() + ":" + a.getState()); // 输出？
        System.out.println(b.getName() + ":" + b.getState()); // 输出？
    }

    // 同步方法争夺锁
    private synchronized void testMethod() {
        try {
            Thread.sleep(2000L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    public class NoneLock {

        static class ThreadA implements Runnable {
            @Override
            public void run() {
                for (int i = 0; i < 100; i++) {
                    System.out.println("Thread A " + i);
                }
            }
        }

        static class ThreadB implements Runnable {
            @Override
            public void run() {
                for (int i = 0; i < 100; i++) {
                    System.out.println("Thread B " + i);
                }
            }
        }


    }

    // public static void main(String[] args) {
    //     Thread a = new Thread(new NoneLock.ThreadA());
    //     a.start();
    //     Thread b = new Thread(new NoneLock.ThreadB());
    //     b.start();
    //
    //     System.out.println(a.getName() + ":" + a.getState()); // 输出？
    //     System.out.println(b.getName() + ":" + b.getState()); // 输出？
    // }


    @Test
    void test17new() {
        // 使用文本块并正确填充所有参数
        String content = """
                %s在（%s）中创建任务（%s），添加你为处理人，优先级：%s，计划时间：%s，计划工时：%s，请前往任务事项处理。
                """
                .formatted("人名", "项目名", "任务名", "暂无", "暂无", "暂无");
        System.out.println(content);

    }

    @Test
    void testObjectKey4HashMap() {
        Map<StockDetailKeyVo, String> map = new HashMap<>();
        Date productDate = new Date();
        StockDetailKeyVo stockDetailKeyVo = StockDetailKeyVo.of("1", 2L, productDate);
        StockDetailKeyVo stockDetailKeyVo2 = StockDetailKeyVo.of("1", 2L, productDate);
        map.put(StockDetailKeyVo.of("1", 2L, productDate), "1");
        map.put(StockDetailKeyVo.of("1", 2L, productDate), "2");
        map.put(stockDetailKeyVo, "2");
        map.put(stockDetailKeyVo2, "2");
        System.out.println(map.size());

    }

    @Test
    void testCollectionIterator() {
        List<String> codeList = List.of();
        List<String> list = new LinkedList<>();
        Iterator<String> codeIterator = codeList.iterator();
        List<String> list2 = null;
        Iterator<String> it = list2.iterator(); // NullPointerException
        while (codeIterator.hasNext()) {
            String code = codeIterator.next();
            System.out.println(code);
        }
    }

    @Test
    void testSwitch() {

        String value = null;

        switch (value) {
            case "A" -> System.out.println("是 A");
            case "B" -> System.out.println("是 B");
            default -> System.out.println("进入了 default (包括 null 的情况)");
        }

        System.out.println("程序正常结束，未报错");
    }

    @Test
    void testEmptyListStream() {
        List<String> list = Collections.emptyList();
        list.stream().forEach(System.out::println);
    }


    @Test
    void testBreakContinue() {
        for (int i = 0; i < 10; i++) {
            if (i == 5) {
                break;
            }
            System.out.println(i);
        }

        for (int i = 10; i < 20; i++) {
            if (i == 15) {
                continue;
            }
            System.out.println(i);
        }
    }

    @Test
    void poiPhotoSize() {
        List<Student> students = new ArrayList<>();

        Student s = new Student();
        s.setStudentId("20260001");
        s.setName("张三");
        s.setGender("男");
        s.setAge(18);
        s.setClassName("高三1班");
        s.setPhone("13800000000");
        s.setAddress("北京市海淀区");
        s.setPhotoUrl("https://picsum.photos/200");

        students.add(s);

        // Workbook workbook = StudentExcelExport.export(students);

        // response.setContentType(
        //         "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        //
        // response.setHeader(
        //         "Content-Disposition",
        //         "attachment;filename=students.xlsx");
        //
        // workbook.write(response.getOutputStream());
        // workbook.close();
    }

    @Test
    void testNum_() {
        // 1000000 方便阅读
        System.out.println(1_000_000);
    }

    @Test
    void testGetTheStartAndEndTimesOfThisWeek() {
        // 获取本周的开始时间 使用LocalDateTime
        // LocalDateTime start = LocalDateTime.now().with(DayOfWeek.MONDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
        // LocalDateTime end = LocalDateTime.now().with(DayOfWeek.SUNDAY).withHour(23).withMinute(59).withSecond(59).withNano(0);

        LocalDate now = LocalDate.now();
        LocalDateTime start = now.with(DayOfWeek.MONDAY).atStartOfDay();
        LocalDateTime end = now.with(DayOfWeek.SUNDAY).atTime(23, 59, 59);
        /**
         * 本周的开始时间：2026-05-18T00:00:00
         * 本周的结束时间：2026-05-24T23:59:59
         */
        System.out.println("本周的开始时间：" + start);
        System.out.println("本周的结束时间：" + end);

        // 验证代码
        LocalDateTime now3 = LocalDateTime.of(2026, 5, 24, 10, 0); // 周日
        LocalDateTime monday = now3.with(DayOfWeek.MONDAY);
        System.out.println(monday); // 2026-05-18T10:00（上周一）

        // 如果今天是周一（5月18日）
        LocalDateTime now2 = LocalDateTime.of(2026, 5, 18, 10, 0);
        LocalDateTime monday2 = now2.with(DayOfWeek.MONDAY);
        System.out.println(monday2); // 2026-05-18T10:00（本周一）
    }

    @Test
    void testCalculateTimeDifferenceInHours() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Date date1 = sdf.parse("2023-04-01 00:00");
        Date date2 = sdf.parse("2023-04-02 01:30");

        long diffInMilliseconds = date2.getTime() - date1.getTime();
        if (diffInMilliseconds < 0) {
            System.out.println("0h");
        }
        System.out.println(diffInMilliseconds / 3600000.0 + "h");
    }

    public static void main(String[] args) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            Date date1 = sdf.parse("2023-04-01 00:00");
            Date date2 = sdf.parse("2023-04-02 01:30");
            long diffInMilliseconds = date2.getTime() - date1.getTime();
            if (diffInMilliseconds < 0) {
                System.out.println("0h");
            }
            System.out.println(diffInMilliseconds / 3600000.0 + "h");
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

    }
}
