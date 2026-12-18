ΜΕΛΗ ΟΜΑΔΑΣ


 -Θεόδωρος Εφαπλωματάς      (ΑΜ: 5880)
 -Αναστάσιος Θεοδώρου       (ΑΜ: 5884)
 -Αθανάσιος Χατζηπέτρος     (ΑΜ: 5862)


ΠΕΡΙΒΑΛΛΟΝ & ΒΙΒΛΙΟΘΗΚΕΣ

Έκδοση Java: Java 14.
Οι εξωτερικές βιβλιοθήκες κατεβαίνουν αυτόματα μέσω Maven:
Apache POI (poi-ooxml 5.5.1) για εξαγωγή αρχείων PowerPoint (.pptx)
Apache Log4j (log4j-core 2.24.3)
JUnit 5 (junit-jupiter 5.10.2) για την εκτέλεση των unit/integration tests
Όλα τα μονοπάτια αρχείων είναι σχετικά.


ΟΔΗΓΙΕΣ ΕΚΤΕΛΕΣΗΣ ΣΤΟ ECLIPSE

Α) Εισαγωγή στο Eclipse:
   File -> Import -> Existing Maven Projects -> επιλογή του φακέλου
   5862_5880_5884_reportmanager.

Β) Εκτέλεση Console Client: 
   Δεξί κλικ στο:
   src/main/java/gr/uoi/cse/reporter/frontend/console/SampleReportClient.java
   -> Run As -> Java Application
   (Παράγει πλήρη και φιλτραρισμένα αρχεία .html και .pptx στον φάκελο target/sample-output).

Γ) Εκτέλεση Swing Client:
   Δεξί κλικ στο:
   src/main/java/gr/uoi/cse/reporter/frontend/swing/ReportManagerSwingApp.java
   -> Run As -> Java Application

Δ) Εκτέλεση Ελέγχων (JUnit 5 Tests):
   Δεξί κλικ στον φάκελο src/test/java (ή σε όλο το project)
   -> Run As -> JUnit Test
   Περιλαμβάνονται 5 κλάσεις ελέγχου (35 μέθοδοι @Test) που καλύπτουν
   όλα τα Happy Day και Rainy Day / ακραία σενάρια για model, storage, export και service.