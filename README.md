# OpenCart Selenium Automation

[Türkçe](#türkçe) | [English](#english)

---

# Türkçe

## Proje Hakkında

Bu proje, OpenCart e-ticaret uygulamasının temel kullanıcı akışlarını doğrulamak için Java, Selenium WebDriver, TestNG ve Maven kullanılarak geliştirilmiş bir UI test otomasyon projesidir. Page Object Model (POM) yaklaşımı ile sayfa etkileşimleri ve test senaryoları birbirinden ayrılmıştır.

Projede ayrıca Maven Surefire test raporlarını inceleyen, test kanıtlarını doğrulayan ve doğrulanmış başarısız testleri OpenAI ile analiz eden kanıta dayalı bir AI destekli hata analizi bileşeni bulunmaktadır.

## Kullanılan Teknolojiler

- Java 21
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model (POM)
- OpenAI Java SDK
- Git ve GitHub Actions

## Test Kapsamı

Selenium/TestNG test paketi başlıca şu kullanıcı akışlarını kapsar:

- **Kimlik doğrulama:** Başarılı ve başarısız giriş senaryoları
- **Ürün ve arama:** Ürün arama, ürün detayları, fiyat ve görsel kontrolleri
- **Sepet:** Ürün ekleme, adet güncelleme, ürün kaldırma, sepet toplamı ve boş sepet kontrolleri
- **Ödeme:** Ödeme sayfası, adres, kargo ve ödeme doğrulamaları
- **Sipariş:** Uçtan uca ödeme ve sipariş tamamlama senaryoları

Page Object Model, locator ve sayfa aksiyonlarını sayfa sınıflarında tutar. Test sınıfları ise senaryoları çalıştırır ve beklenen davranışları doğrular.

## AI Destekli Test Hata Analizi

### Mimari

```text
Selenium / TestNG
       |
       v
Maven Surefire XML Raporları
       |
       v
TestReportReader
       |
       v
EvidenceValidator
       |
       +---- Kanıt tutarsızlığı ---> Analizi durdur (API çağrısı yok)
       |
       v
FailureAnalyzer (OpenAI API)
       |
       v
Markdown Hata Analizi Raporu
```

### Nasıl Çalışır?

1. TestNG, otomasyon testlerini Maven Surefire üzerinden çalıştırır.
2. Surefire, `target/surefire-reports` dizinine XML raporları üretir.
3. `TestReportReader`, test paketi özetlerini ve test senaryolarının sonuçlarını okur.
4. `EvidenceValidator`, XML içindeki test, failure, error ve skipped sayaçlarını ayrıştırılan test sonuçlarıyla karşılaştırır.
5. Kanıt doğrulaması başarısız olursa AI analizi başlatılmaz.
6. Tüm testler başarılıysa gereksiz OpenAI API çağrısı yapılmaz.
7. Doğrulanmış failure veya error varsa yalnızca ilgili başarısız test kanıtları analiz için OpenAI API'ye gönderilir.
8. Analiz, `target/ai-analysis/failure-analysis.md` dosyasına yazılır.

AI çıktısı; doğrudan gözlemlenen kanıtları, olası hipotezleri, bilinmeyenleri ve önerilen sonraki kontrolleri ayrı başlıklar altında sunar. AI tarafından üretilen açıklamalar doğrulanması gereken hipotezlerdir; kök neden veya yayın kararı olarak kabul edilmez.

### API Yapılandırması

OpenAI API anahtarını ortam değişkeni olarak tanımlayın. API anahtarını veya başka gizli bilgileri Git deposuna eklemeyin.

Windows CMD:

```bat
set OPENAI_API_KEY=your_api_key
```

PowerShell:

```powershell
$env:OPENAI_API_KEY="your_api_key"
```

Entegrasyon OpenAI Java SDK üzerinden `GPT_6_2_SOL` modelini kullanır.

### Testleri Çalıştırma

OpenCart uygulamasının `testBase/BaseClass.java` içinde yapılandırılmış URL üzerinden erişilebilir olduğundan emin olun. Ardından proje kök dizininde:

```bash
mvn clean test
```

Surefire XML raporları `target/surefire-reports` altında oluşturulur.

### AI Hata Analizini Çalıştırma

Test raporlarını analiz etmek için:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test
```

Varsayılan rapor kaynağı:

```text
target/surefire-reports
```

Varsayılan analiz çıktısı:

```text
target/ai-analysis/failure-analysis.md
```

Rapor dizini ve çıktı dosyası isteğe bağlı argümanlarla değiştirilebilir:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test "-Dexec.args=target/surefire-reports target/ai-analysis/custom-report.md"
```

## Doğrulama Sonuçları

Yerel doğrulama kapsamında:

- **Selenium/TestNG:** 37 test çalıştırıldı; 0 failure, 0 error ve 0 skipped sonucu alındı.
- **Başarılı test akışı:** 37 testlik Surefire raporu okundu, Markdown raporu üretildi ve başarısız test olmadığı için OpenAI API çağrısı atlandı.
- **Kontrollü hata akışı:** Ayrı bir sentetik Surefire XML dosyasıyla 1 failure senaryosu test edildi. Kanıt doğrulaması geçti, OpenAI analizi çalıştı ve analiz raporu üretildi.
- **Analiz çıktısı:** Gözlemlenen kanıtlar, hipotezler, bilinmeyenler ve sonraki kontroller birbirinden ayrıldı.

Kontrollü hata senaryosu gerçek Selenium testini veya OpenCart veritabanını değiştirmeden, izole bir test raporu dosyası üzerinden gerçekleştirildi.

## GitHub Actions

GitHub Actions workflow'u Java 21 ortamında aşağıdaki komutu çalıştırır:

```bash
mvn --batch-mode -DskipTests test-compile
```

Bu workflow yalnızca ana ve test Java kaynaklarının derlenmesini doğrular. Selenium uçtan uca testlerini veya OpenAI API analizini çalıştırmaz. Mevcut Selenium testleri geliştiricinin yerel OpenCart kurulumuna, AI analizi ise API kimlik bilgilerine bağlıdır.

Dolayısıyla GitHub Actions sonucu bir derleme kontrolüdür; tam Selenium ve AI akışlarının doğrulaması yukarıda belirtilen şekilde yerel ortamda yapılmıştır.

## Önemli Notlar

- Rapor okuyucu Maven Surefire `TEST-*.xml` dosyalarını hedefler.
- XML sayaçları ile ayrıştırılan sonuçlar uyuşmazsa AI analizi engellenir.
- Başarılı testler modele gönderilmez.
- Hata raporları paylaşılmadan önce hassas veriler açısından incelenmelidir.
- AI analizi QA incelemesinin ve hata ayıklamanın yerine geçmez.
- OpenAI API anahtarı ortam değişkeni olarak tutulmalı ve depoya commit edilmemelidir.

## Proje Durumu

Selenium otomasyon paketi, Surefire rapor okuyucusu, kanıt doğrulama kapısı ve koşullu OpenAI hata analizi yerel ortamda doğrulanmıştır. GitHub Actions tarafında Java derleme kontrolü aktiftir.

---

# English

## Project Overview

This project is a Java-based UI test automation framework for the OpenCart e-commerce application. It uses Selenium WebDriver, TestNG, and Maven, and follows the Page Object Model (POM) to separate page interactions from test scenarios.

The repository also includes an evidence-based, AI-assisted test failure analysis component. It reads Maven Surefire reports, validates test evidence, and uses the OpenAI API to analyze validated failed or errored test cases.

## Technologies

- Java 21
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model (POM)
- OpenAI Java SDK
- Git and GitHub Actions

## Test Coverage

The Selenium/TestNG suite covers key OpenCart user journeys:

- **Authentication:** Positive and negative login scenarios
- **Products and search:** Product search, product details, price and image checks
- **Basket:** Adding products, quantity updates, item removal, basket totals and empty basket checks
- **Checkout:** Checkout page, address, shipping and payment validations
- **Orders:** End-to-end checkout and order completion scenarios

The Page Object Model keeps locators and page actions in page classes, while test classes execute scenarios and verify expected behavior.

## AI-Assisted Test Failure Analysis

### Architecture

```text
Selenium / TestNG
       |
       v
Maven Surefire XML Reports
       |
       v
TestReportReader
       |
       v
EvidenceValidator
       |
       +---- Evidence mismatch ---> Stop (no API request)
       |
       v
FailureAnalyzer (OpenAI API)
       |
       v
Markdown Failure Analysis Report
```

### How It Works

1. TestNG executes the automated tests through Maven Surefire.
2. Surefire generates XML reports under `target/surefire-reports`.
3. `TestReportReader` parses suite summaries and individual test-case outcomes.
4. `EvidenceValidator` compares declared test, failure, error, and skipped counters with parsed outcomes.
5. If evidence validation fails, AI analysis is blocked.
6. If all tests pass, no unnecessary OpenAI API request is made.
7. If validated failures or errors exist, only the relevant failed/error evidence is sent to the OpenAI API.
8. The analysis is written to `target/ai-analysis/failure-analysis.md`.

The AI output separates directly observed evidence, possible hypotheses, unknowns, and recommended follow-up checks. AI-generated explanations are hypotheses to investigate, not confirmed root causes or release decisions.

### API Configuration

Set your OpenAI API key as an environment variable. Never commit API keys or other secrets to the repository.

Windows Command Prompt:

```bat
set OPENAI_API_KEY=your_api_key
```

PowerShell:

```powershell
$env:OPENAI_API_KEY="your_api_key"
```

The integration uses the OpenAI Java SDK with the `GPT_6_2_SOL` model.

### Running the Tests

Make sure the OpenCart application is reachable at the URL configured in `testBase/BaseClass.java`. From the project root, run:

```bash
mvn clean test
```

Surefire XML reports are generated under `target/surefire-reports`.

### Running AI Failure Analysis

Run the analysis tool with:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test
```

Default input directory:

```text
target/surefire-reports
```

Default output file:

```text
target/ai-analysis/failure-analysis.md
```

The reports directory and output file can be overridden with optional arguments:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test "-Dexec.args=target/surefire-reports target/ai-analysis/custom-report.md"
```

## Validation Results

The following scenarios were validated locally:

- **Selenium/TestNG suite:** 37 tests executed with 0 failures, 0 errors, and 0 skipped tests.
- **Passing-test path:** The 37-test Surefire report was parsed, a Markdown report was generated, and the OpenAI API call was correctly skipped because no failures were present.
- **Controlled failure path:** An isolated synthetic Surefire XML fixture with 1 failure was used. Evidence validation passed, OpenAI analysis ran, and an analysis report was generated.
- **Analysis output:** Observed evidence, hypotheses, unknowns, and follow-up checks were presented separately.

The controlled failure scenario used an isolated report fixture and did not modify the real Selenium tests or the OpenCart database.

## GitHub Actions

The GitHub Actions workflow uses Java 21 and runs:

```bash
mvn --batch-mode -DskipTests test-compile
```

This workflow validates compilation of the production and test Java sources only. It does **not** execute Selenium end-to-end tests or call the OpenAI API. The current Selenium suite depends on a locally running OpenCart instance, while AI analysis requires API credentials.

Therefore, the GitHub Actions result is a compile check. The full Selenium suite and both AI analysis paths were validated locally as described above.

## Important Notes

- The report reader currently targets Maven Surefire `TEST-*.xml` files.
- Evidence validation blocks AI analysis when XML counters and parsed outcomes do not match.
- Passing tests are not sent to the model.
- Review test report data for sensitive information before sharing it.
- AI-generated analysis does not replace QA investigation or debugging.
- Keep the OpenAI API key in an environment variable and never commit it.

## Project Status

The Selenium automation suite, Surefire report reader, evidence validation gate, and conditional OpenAI failure analysis have been validated locally. GitHub Actions provides Java compilation validation.
