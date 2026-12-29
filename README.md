# บันทึกรายได้ Android

แอป Android native เขียนด้วย Kotlin ใช้ SQLite ในเครื่องสำหรับเก็บข้อมูลถาวร

## ฟังก์ชัน
- กรอกจำนวนเงินเป็นตัวเลขจำนวนเต็มบาท
- บันทึกรายการพร้อมวันและเวลา
- สรุปรายได้วันนี้ / สัปดาห์นี้ (เริ่มวันจันทร์) / เดือนนี้
- แก้ไขจำนวนเงินย้อนหลัง
- ลบรายการพร้อมหน้าต่างยืนยัน
- ข้อมูลเก็บใน SQLite ภายในเครื่อง ไม่ต้องใช้อินเทอร์เน็ต

## วิธีสร้าง APK
1. ติดตั้ง Android Studio รุ่นล่าสุดที่รองรับ Android Gradle Plugin 8.7.3
2. เปิด Android Studio > Open แล้วเลือกโฟลเดอร์ `IncomeTrackerAndroid`
3. รอ Gradle Sync และติดตั้ง Android SDK Platform 35 หากระบบแจ้ง
4. เลือกเมนู Build > Build Bundle(s) / APK(s) > Build APK(s)
5. ไฟล์ APK จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`

## ติดตั้งบนมือถือ
ส่งไฟล์ `app-debug.apk` ไปยังมือถือ Android แล้วเปิดไฟล์เพื่อติดตั้ง
อาจต้องอนุญาต “ติดตั้งแอปที่ไม่รู้จัก” สำหรับแอปที่ใช้เปิดไฟล์ APK

## หมายเหตุ
ข้อมูลเก็บอยู่ในเครื่องที่ติดตั้งแอป การถอนการติดตั้งหรือล้างข้อมูลแอปอาจทำให้ข้อมูลหาย
ควรสำรองข้อมูลก่อนถอนการติดตั้ง

## สร้าง APK โดยไม่ใช้ Android Studio (GitHub Actions)
1. สมัคร/เข้าสู่ระบบ GitHub ที่ https://github.com
2. สร้าง repository ใหม่ และอัปโหลดไฟล์ทั้งหมดในโฟลเดอร์โปรเจกต์นี้ (รวมโฟลเดอร์ `.github`)
3. เปิดแท็บ Actions ใน repository และเลือก `Build Android APK`
4. กด `Run workflow` (หรือ push ไฟล์ไปยัง branch `main`)
5. เมื่อ workflow สำเร็จ เปิดรายการงานล่าสุด แล้วดาวน์โหลด Artifact ชื่อ `income-tracker-debug-apk`
6. แตก ZIP ที่ดาวน์โหลด จะได้ไฟล์ `app-debug.apk` สำหรับติดตั้งบน Android

หมายเหตุ: GitHub Actions จะคอมไพล์ในเครื่องเซิร์ฟเวอร์ของ GitHub โดยไม่ต้องติดตั้ง Android Studio ในเครื่องของคุณ
