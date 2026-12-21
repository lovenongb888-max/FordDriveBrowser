# Ford Drive Browser — Android Native (Kotlin)

เวอร์ชัน 1.1.0 — โปรเจกต์ Android Studio พร้อม workflow สำหรับ Build APK บน GitHub Actions

## สิ่งที่ใช้งานได้ในโปรเจกต์นี้
- เว็บเบราว์เซอร์พื้นฐานบนมือถือ Android (WebView)
- แถบที่อยู่: เปิด URL หรือค้นหาผ่าน Google
- ย้อนกลับ / หน้าแรก / รีเฟรช
- ปุ่มเปิด Google Maps ผ่านแอป Google Maps
- ปุ่มเปิดแอป YouTube อย่างเป็นทางการ
- ออกแบบธีมสีน้ำเงินเข้มสำหรับ Ford
- เก็บสถานะหน้าเว็บเมื่อหมุนหน้าจอ
- GitHub Actions สำหรับสร้าง Debug APK

## ข้อจำกัดที่ต้องทราบก่อนติดตั้งใน Ford Ranger
**โปรเจกต์นี้ไม่สามารถส่งหน้า Browser หรือวิดีโอ YouTube ไปแสดงบนหน้าจอ Ford SYNC 4A ผ่าน Android Auto ได้ในขณะนี้**

ตามเอกสาร Android for Cars ปัจจุบัน:
- Android Auto รองรับแอปจอดรถเฉพาะบางหมวด; Browser เป็นหมวดที่ระบุสำหรับ Android Automotive OS ไม่ใช่ Android Auto
- วิดีโอ YouTube บน Android Auto ต้องใช้ Android 17+ และรถที่ Google ระบุว่ารองรับเท่านั้น และไม่รองรับรถทุกรุ่น/ทุกภูมิภาค
- รายชื่อรถที่ Google เผยแพร่ในหน้าช่วยเหลือปัจจุบันยังไม่มี Ford Ranger
- Android Auto จะจัดการการหยุดวิดีโอเมื่อรถออกจากเกียร์จอดในรถที่รองรับ

ดังนั้นใน Ford Next-Gen Ranger SYNC 4A:
- ใช้ Google Maps บนจอรถผ่าน Android Auto ได้ตามความเข้ากันได้ของรถ/มือถือ
- ปิดหน้าจอมือถือได้ระหว่างที่ Google Maps ทำงานผ่าน Android Auto ตามปกติ
- เปิด YouTube บนมือถือได้เมื่อรถจอด แต่โปรเจกต์นี้ไม่ทำให้ YouTube ขึ้นจอ SYNC 4A
- ใช้ปุ่ม Google Maps ในแอปเพื่อส่งการนำทางไปยัง Google Maps

## Build APK ด้วย Android Studio
1. แตก ZIP
2. เปิดโฟลเดอร์ `FordDriveBrowser` ใน Android Studio
3. ใช้ JDK 17 และติดตั้ง Android SDK Platform 35
4. Sync Project with Gradle Files
5. เลือก Build > Build Bundle(s) / APK(s) > Build APK(s)
6. ไฟล์จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`

## Build APK ผ่าน GitHub Actions
1. สร้าง repository ใหม่บน GitHub
2. อัปโหลดไฟล์ทั้งหมดในโฟลเดอร์นี้ไปที่ root ของ repository
3. เปิดแท็บ Actions
4. เลือก `Build Ford Drive Browser APK` แล้วกด Run workflow
5. ดาวน์โหลด Artifact ชื่อ `FordDriveBrowser-debug`

## ทดสอบก่อนใช้งานจริง
- ติดตั้ง APK บนโทรศัพท์ Android
- ทดสอบการเปิดเว็บไซต์และปุ่ม Maps/YouTube
- เชื่อมต่อ Wireless Android Auto กับ SYNC 4A
- เปิด Google Maps บนจอรถและปิดหน้าจอโทรศัพท์เพื่อทดสอบการนำทางต่อเนื่อง

โปรเจกต์นี้เป็นแอปมือถือพร้อม build workflow ไม่ใช่แอป Android Auto ที่ได้รับการรับรองหรือแอปวิดีโอสำหรับจอรถ
