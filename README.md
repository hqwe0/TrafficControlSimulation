# Traffic Light Control System Based on Vehicle Density

Bu proje, dört yönlü bir kavşakta araç yoğunluğuna göre trafik ışığı sürelerini hesaplayan ve bu sürelere göre araç akışını simüle eden bir JavaFX uygulamasıdır.

## Gereksinimler

- Java JDK 17 veya üzeri
- JavaFX 21 (JavaFX SDK)
- IntelliJ IDEA (veya benzer bir IDE)

## Projeyi Başlatma Adımları (IntelliJ IDEA)

1. **IntelliJ IDEA** uygulamasını açın.
2. Menüden `File > Open` yolunu izleyin.
3. Açılan pencerede proje klasörünü (`Trafik_Kontrol_Sistemi` gibi) seçin ve **OK** butonuna tıklayın.
4. IntelliJ bir uyarı gösterirse "**Trust Project**" seçeneğini tıklayarak projeyi güvenilir olarak işaretleyin.
5. Proje açıldığında, ana sınıf olan `TrafficSimulationApp.java` dosyasını açın.
6. Sağ üstten yeşil çalıştır (`Run`) butonuna basarak projeyi başlatabilirsiniz.

> **Not:** Proje herhangi bir yapılandırma aracı (Maven, Gradle) kullanmadan doğrudan `.java` ve `.fxml` dosyalarıyla çalışmaktadır.

> JavaFX'i tanımlamak için VM options kısmına şu satırı eklemeniz gerekebilir:

```
--module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml
```

📌 Yukarıdaki `/path/to/javafx-sdk-21/lib` yolunu kendi bilgisayarınızdaki SDK konumuna göre değiştirin.

## Proje İçeriği

- `TrafficController.java`: Işık geçişlerini ve sayaçları yöneten sınıf.
- `TrafficCalculator.java`: Araç sayılarına göre ışık sürelerini hesaplar.
- `TrafficLight.java`: Işık sürelerini ve geçiş mantığını içerir.
- `Car.java` & `CarCreator.java`: Araç nesnelerini oluşturur ve animasyonları yönetir.
- `hello-view.fxml`: Uygulama arayüzü.
- `Visual_Programming_Report_Group2.docx`: Projenin resmi raporu.
