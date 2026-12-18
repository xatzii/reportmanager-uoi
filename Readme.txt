============================================================
ΠΑΝΕΠΙΣΤΗΜΙΟ ΙΩΑΝΝΙΝΩΝ - ΤΜΗΜΑ ΜΗΧΑΝΙΚΩΝ Η/Υ & ΠΛΗΡΟΦΟΡΙΚΗΣ
Μάθημα: Ανάπτυξη Λογισμικού (Π. Βασιλειάδης)
Εργασία: Σύστημα Διαχείρισης Αναφορών (Report Manager)
============================================================

1. ΜΕΛΗ ΟΜΑΔΑΣ (ΑΜ: 5862, 5880, 5884)
------------------------------------------------------------
- Αθανάσιος Χατζηπέτρος     (ΑΜ: 5862)
- Θεόδωρος Εφαπλωματάς      (ΑΜ: 5880)
- Αναστάσιος Θεοδώρου       (ΑΜ: 5884)


2. ΠΕΡΙΒΑΛΛΟΝ & ΒΙΒΛΙΟΘΗΚΕΣ
------------------------------------------------------------
- Έκδοση Java: Java 14 (ρυθμισμένη στο pom.xml με source/target 14).
- Διαχείριση εξαρτήσεων: Maven (pom.xml).
  Οι εξωτερικές βιβλιοθήκες κατεβαίνουν αυτόματα μέσω Maven:
  * Apache POI (poi-ooxml 5.5.1) για εξαγωγή αρχείων PowerPoint (.pptx)
  * Apache Log4j (log4j-core 2.24.3)
  * JUnit 5 (junit-jupiter 5.10.2) για την εκτέλεση των unit/integration tests
- Όλα τα μονοπάτια αρχείων (εικόνες, TSV και αρχεία εξόδου) είναι σχετικά (relative paths),
  ώστε το project να εκτελείται αυτούσιο σε οποιονδήποτε υπολογιστή.


3. ΟΔΗΓΙΕΣ ΕΚΤΕΛΕΣΗΣ ΣΤΟ ECLIPSE / MAVEN
------------------------------------------------------------
Α. Εισαγωγή στο Eclipse:
   File -> Import -> Existing Maven Projects -> επιλογή του φακέλου
   5862_5880_5884_reportmanager.

Β. Εκτέλεση Ενδεικτικού Πελάτη Κονσόλας (Console Client):
   Δεξί κλικ στο:
   src/main/java/gr/uoi/cse/reporter/frontend/console/SampleReportClient.java
   -> Run As -> Java Application
   (Παράγει πλήρη και φιλτραρισμένα αρχεία .html και .pptx στον φάκελο target/sample-output).

Γ. Εκτέλεση Γραφικού Περιβάλλοντος (Swing GUI Client):
   Δεξί κλικ στο:
   src/main/java/gr/uoi/cse/reporter/frontend/swing/ReportManagerSwingApp.java
   -> Run As -> Java Application

Δ. Εκτέλεση Ελέγχων (JUnit 5 Tests):
   Δεξί κλικ στον φάκελο src/test/java (ή σε όλο το project)
   -> Run As -> JUnit Test
   (Ή από τερματικό με Maven: mvn test).
   Περιλαμβάνονται 5 κλάσεις ελέγχου (35 μέθοδοι @Test) που καλύπτουν
   όλα τα Happy Day και Rainy Day / ακραία σενάρια για model, storage, export και service.
