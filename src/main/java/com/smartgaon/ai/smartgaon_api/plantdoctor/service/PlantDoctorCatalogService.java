package com.smartgaon.ai.smartgaon_api.plantdoctor.service;

import com.smartgaon.ai.smartgaon_api.plantdoctor.entity.PlantDiseaseCatalog;
import com.smartgaon.ai.smartgaon_api.plantdoctor.repository.PlantDiseaseCatalogRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlantDoctorCatalogService {

    private final PlantDiseaseCatalogRepository catalogRepository;

    @PostConstruct
    public void initDefaultCatalogIfEmpty() {
        try {
            if (catalogRepository.count() == 0) {
                log.info("[PlantDoctorCatalog] Seeding default ICAR disease & crop catalog...");
                seedDefaultCatalog();
            }
        } catch (Exception ex) {
            log.warn("[PlantDoctorCatalog] Auto-seed warning: {}", ex.getMessage());
        }
    }

    /** Return active disease catalog entries shaped cleanly for CropDoctorScanner UI. */
    public List<Map<String, Object>> getCatalog() {
        List<PlantDiseaseCatalog> items = catalogRepository.findByActiveTrueOrderBySortOrderAscIdAsc();
        if (items.isEmpty()) {
            seedDefaultCatalog();
            items = catalogRepository.findByActiveTrueOrderBySortOrderAscIdAsc();
        }
        return items.stream().map(this::toFrontendMap).collect(Collectors.toList());
    }

    private Map<String, Object> toFrontendMap(PlantDiseaseCatalog item) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", item.getDiseaseKey());
        m.put("targetCropId", item.getTargetCropId());
        m.put("category", item.getCategory());
        m.put("icon", item.getIcon());
        m.put("crop_en", item.getCropEn());
        m.put("crop_hi", item.getCropHi());
        m.put("crop_mr", item.getCropMr());
        m.put("disease_en", item.getDiseaseEn());
        m.put("disease_hi", item.getDiseaseHi());
        m.put("disease_mr", item.getDiseaseMr());
        m.put("severity_en", item.getSeverityEn());
        m.put("severity_hi", item.getSeverityHi());
        m.put("severity_mr", item.getSeverityMr());
        m.put("severityLevel", item.getSeverityLevel());
        m.put("confidence", "ICAR Reference");
        m.put("symptoms_en", item.getSymptomsEn());
        m.put("symptoms_hi", item.getSymptomsHi());
        m.put("symptoms_mr", item.getSymptomsMr());
        m.put("organic_en", item.getOrganicEn());
        m.put("organic_hi", item.getOrganicHi());
        m.put("organic_mr", item.getOrganicMr());
        m.put("chemical_en", item.getChemicalEn());
        m.put("chemical_hi", item.getChemicalHi());
        m.put("chemical_mr", item.getChemicalMr());
        m.put("home_en", item.getHomeEn());
        m.put("home_hi", item.getHomeHi());
        m.put("home_mr", item.getHomeMr());
        m.put("dosePerLiter", item.getDosePerLiter());
        m.put("unit", item.getUnit());
        m.put("estimatedCostInr", item.getEstimatedCostInr());
        m.put("precautions_en", item.getPrecautionsEn());
        m.put("precautions_hi", item.getPrecautionsHi());
        m.put("precautions_mr", item.getPrecautionsMr());
        return m;
    }

    private void seedDefaultCatalog() {
        List<PlantDiseaseCatalog> defaults = List.of(
                PlantDiseaseCatalog.builder()
                        .diseaseKey("brinjal_borer_blight").targetCropId("brinjal").category("vegetables").icon("🍆").sortOrder(1)
                        .cropEn("Brinjal / Eggplant (Solanum melongena)").cropHi("बैंगन (Brinjal / Eggplant)").cropMr("वांगी / बैंगन (Brinjal / Eggplant)")
                        .diseaseEn("Shoot & Fruit Borer and Phomopsis Blight (Leucinodes / Phomopsis)").diseaseHi("बैंगन का तना व फल छेदक एवं फोमोप्सिस झुलसा (Fruit Borer & Blight)").diseaseMr("वांग्यावरील शेंडा व फळ पोखरणारी अळी आणि करपा रोग")
                        .severityLevel("critical").severityEn("Critical").severityHi("अत्यधिक गंभीर (Critical)").severityMr("अति तीव्र (Critical)")
                        .dosePerLiter(0.4).unit("ml").estimatedCostInr(420)
                        .symptomsEn("Drooping and withering of growing shoot tips; circular brown spots on leaves; boreholes on fruits with larval frass causing fruit rot.")
                        .symptomsHi("पौधे की नई कोमल शाखाओं के सिरे मुरझाकर सूख जाते हैं। पत्तियों पर भूरे धब्बे बनते हैं और फलों में छेद करके सुंडी अंदर घुस जाती है।")
                        .symptomsMr("वांग्याच्या झाडांचे कोवळे शेंडे वाळून खाली झुकतात. पानांवर तपकिरी डाग पडतात व फळांना छिद्रे पडून अळी आत शिरते.")
                        .organicEn("Install Lucin-lure Pheromone Traps @ 12 traps/acre. Spray Neem Oil (1500 PPM) @ 5 ml/L or Bt @ 2 g/L.")
                        .organicHi("ल्यूसिन-ल्यूर फेरोमोन ट्रैप (12/एकड़) लगाएं। नीम तेल (1500 PPM) @ 5 मिली/लीटर या बीटी @ 2 ग्राम/लीटर छिड़कें।")
                        .organicMr("लुसीन-लूर कामगंध सापळे (१२/एकर) लावावेत. कडुनिंब तेल @ ५ मिली/लिटर किंवा बीटी @ २ ग्रॅम/लिटर फवारावे.")
                        .chemicalEn("Spray Chlorantraniliprole 18.5% SC (Coragen) @ 0.4 ml/L or Emamectin Benzoate 5% SG @ 0.5 g/L + Mancozeb 75% WP @ 2.5 g/L.")
                        .chemicalHi("कोराजन (Chlorantraniliprole 18.5% SC) @ 0.4 मिली/लीटर या इमामेक्टिन बेंजोएट 5% SG @ 0.5 ग्राम/लीटर + मैंकोजेब @ 2.5 ग्राम/लीटर स्प्रे करें।")
                        .chemicalMr("कोराजन @ ०.४ मिली/लिटर किंवा इमामेक्टिन बेन्झोएट @ ०.५ ग्रॅम/लिटर + मॅनकोझेब @ २.५ ग्रॅम/लिटर फवारावे.")
                        .homeEn("Hand-clip wilted shoots and bored fruits weekly; spray Agni-Astra @ 30ml/L and dust wood ash at base.")
                        .homeHi("मुरझाए शिखरों व कीड़े वाले बैंगन तोड़कर नष्ट करें + अग्नि-अस्त्र @ 30 मिली/लीटर छिड़कें और तने पर राख डालें।")
                        .homeMr("किडलेले शेंडे व फळे तोडून नष्ट करावीत + अग्नीअस्त्र @ ३० मिली/लिटर फवारावे व बुंध्याशी राख टाकावी.")
                        .precautionsEn("Clip wilted shoots weekly and alternate insecticide groups to prevent resistance.")
                        .precautionsHi("मुरझाई हुई टहनियों और कीड़े लगे फलों को नष्ट करें। दवा समूह बदलकर स्प्रे करें।")
                        .precautionsMr("किडलेले शेंडे व फळे नष्ट करावीत आणि औषध बदलून फवारावे.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("wheat_rust").targetCropId("wheat").category("grains").icon("🌾").sortOrder(2)
                        .cropEn("Wheat (Triticum aestivum)").cropHi("गेहूं (Wheat)").cropMr("गहू (Wheat)")
                        .diseaseEn("Yellow Rust / Stripe Rust (Puccinia striiformis)").diseaseHi("पीला रतुआ / हल्दी रोग (Stripe Rust)").diseaseMr("पिवळा तांबेरा / पट्टेरी तांबेरा (Yellow Rust)")
                        .severityLevel("critical").severityEn("High / Critical").severityHi("अत्यधिक गंभीर (Critical)").severityMr("अति तीव्र (Critical)")
                        .dosePerLiter(1.0).unit("ml").estimatedCostInr(360)
                        .symptomsEn("Bright yellow-orange powdery pustules arranged in parallel stripes along leaf veins; rubs off on fingers.")
                        .symptomsHi("पत्तियों की नसों के समानांतर चमकीले पीले-नारंगी पाउडर जैसी धारियां दिखती हैं; हाथ पर पीला चूर्ण लगता है।")
                        .symptomsMr("पानांच्या शिरांच्या समांतर पिवळसर-नारंगी पावडरचे पट्टे दिसतात व बोटांवर पिवळी पावडर लागते.")
                        .organicEn("Foliar spray of sour buttermilk (5L/acre in 200L water) or Neem Oil (1500 PPM) @ 4-5 ml/L.")
                        .organicHi("खट्टी छाछ (5 लीटर/एकड़) या नीम तेल (1500 PPM) @ 4-5 मिली/लीटर पानी में मिलाकर छिड़कें।")
                        .organicMr("आंबट ताक (५ लिटर/एकर) किंवा कडुनिंब तेल (१५०० PPM) @ ४-५ मिली/लिटर फवारावे.")
                        .chemicalEn("Spray Propiconazole 25% EC (Tilt) @ 1 ml/L or Tebuconazole 25.9% EC @ 1.25 ml/L in 200L water/acre.")
                        .chemicalHi("प्रोपिकोनाजोल 25% EC (टिल्ट) @ 1 मिली/लीटर या टेबुकोनाजोल 25.9% EC @ 1.25 मिली/लीटर स्प्रे करें।")
                        .chemicalMr("प्रोपिकोनेझोल २५% EC (टिल्ट) @ १ मिली/लिटर किंवा टेबुकोनेझोल २५.९% EC @ १.२५ मिली/लिटर फवारावे.")
                        .homeEn("Aged sour buttermilk spray (5L in 200L water/acre) or fine wood ash dusting early morning.")
                        .homeHi("10-12 दिन पुरानी खट्टी छाछ (5 लीटर/एकड़) का स्प्रे करें अथवा सुबह ओस में लकड़ी की राख बुरकें।")
                        .homeMr("जुने आंबट ताक (५ लिटर/एकर) फवारावे किंवा सकाळी दव असताना लाकडाची राख टाकावी.")
                        .precautionsEn("Spray morning or evening when wind is under 10 km/h.")
                        .precautionsHi("सुबह 10 बजे से पहले या शाम 4 बजे के बाद शांत हवा में छिड़काव करें।")
                        .precautionsMr("सकाळी किंवा संध्याकाळी वारा शांत असताना फवारणी करावी.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("paddy_blast").targetCropId("paddy").category("grains").icon("🍚").sortOrder(3)
                        .cropEn("Paddy / Rice (Oryza sativa)").cropHi("धान / चावल (Paddy / Rice)").cropMr("भात / धान (Paddy / Rice)")
                        .diseaseEn("Rice Blast & False Smut (Magnaporthe / Ustilaginoidea)").diseaseHi("धान का झुलसा व हल्दी/कंडुआ रोग (Blast & False Smut)").diseaseMr("भाताचा करपा व हळद्या रोग (Blast & False Smut)")
                        .severityLevel("critical").severityEn("High / Critical").severityHi("गंभीर (High / Critical)").severityMr("तीव्र (Critical)")
                        .dosePerLiter(1.0).unit("ml").estimatedCostInr(410)
                        .symptomsEn("Yellow-orange velvety smut balls on grains turning greenish-black; spindle leaf lesions and chaffy panicles.")
                        .symptomsHi("धान की बालियों पर पीले-नारंगी से हरे-काले मखमली गोले व पत्तियों पर नाव जैसे धब्बे दिखते हैं।")
                        .symptomsMr("भाताच्या लोंब्यांवर पिवळसर-काळे मखमली गोळे आणि पानांवर करप्याचे डाग दिसतात.")
                        .organicEn("Cow Urine + Hing (2L + 20g in 200L water) or Pseudomonas fluorescens @ 10g/L.")
                        .organicHi("2 लीटर गोमूत्र + 20 ग्राम हींग (200 लीटर पानी) या स्यूडोमोनास @ 10 ग्राम/लीटर छिड़कें।")
                        .organicMr("२ लिटर गोमूत्र + २० ग्रॅम हिंग (२०० लि. पाण्यात) किंवा स्यूडोमोनास @ १० ग्रॅम/लिटर फवारावे.")
                        .chemicalEn("Copper Oxychloride 50% WP @ 2.5g/L or Trifloxystrobin + Tebuconazole (Nativo) @ 0.4g/L or Propiconazole @ 1 ml/L.")
                        .chemicalHi("कॉपर ऑक्सीक्लोराइड @ 2.5 ग्राम/लीटर या नेटिवो @ 0.4 ग्राम/लीटर या प्रोपिकोनाजोल @ 1 मिली/लीटर स्प्रे करें।")
                        .chemicalMr("कॉपर ऑक्सिक्लोराईड @ २.५ ग्रॅम/लिटर किंवा नेटिव्हो @ ०.४ ग्रॅम/लिटर फवारावे.")
                        .homeEn("Fermented cow urine with asafoetida or 5% filtered wood ash decoction.")
                        .homeHi("गोमूत्र (3 लीटर) + हींग (25 ग्राम) 200 लीटर पानी में या 5% राख का छना पानी छिड़कें।")
                        .homeMr("गोमूत्र (३ लिटर) + हिंग (२५ ग्रॅम) २०० लिटर पाण्यात किंवा ५% राखेचे पाणी फवारावे.")
                        .precautionsEn("Spray at panicle emergence; avoid excessive nitrogen fertilizer.")
                        .precautionsHi("बाली निकलते समय छिड़काव करें व अतिरिक्त यूरिया न डालें।")
                        .precautionsMr("लोंबी बाहेर पडताना फवारणी करावी व जादा युरिया टाळावा.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("tomato_blight").targetCropId("tomato").category("vegetables").icon("🍅").sortOrder(4)
                        .cropEn("Tomato (Solanum lycopersicum)").cropHi("टमाटर (Tomato)").cropMr("टोमॅटो (Tomato)")
                        .diseaseEn("Early Blight (Alternaria solani)").diseaseHi("अगेती झुलसा रोग (Early Blight)").diseaseMr("लवकर येणारा करपा रोग (Early Blight)")
                        .severityLevel("moderate").severityEn("Moderate").severityHi("मध्यम (Moderate)").severityMr("मध्यम (Moderate)")
                        .dosePerLiter(2.5).unit("g").estimatedCostInr(320)
                        .symptomsEn("Dark brown concentric rings (target-board spots) on older lower leaves leading to yellowing and leaf drop.")
                        .symptomsHi("निचली पुरानी पत्तियों पर गहरे भूरे गोल छल्लेदार धब्बे बनते हैं और पत्तियां पीली होकर गिरती हैं।")
                        .symptomsMr("खालच्या जुन्या पानांवर काळे-तपकिरी वलयाकार डाग पडून पाने पिवळी पडतात व गळतात.")
                        .organicEn("Trichoderma viride @ 5g/L + copper-fermented sour whey spray.")
                        .organicHi("ट्राइकोडर्मा विरिडी @ 5 ग्राम/लीटर और तांबे के बर्तन की खट्टी छाछ का छिड़काव करें।")
                        .organicMr("ट्रायकोडर्मा व्हिरीडी @ ५ ग्रॅम/लिटर फवारणी आणि मुळांशी आळवणी करावी.")
                        .chemicalEn("Mancozeb 75% WP @ 2.5g/L or Azoxystrobin + Difenoconazole (Amistar Top) @ 1 ml/L.")
                        .chemicalHi("मैंकोजेब 75% WP @ 2.5 ग्राम/लीटर या एमिस्टार टॉप @ 1 मिली/लीटर स्प्रे करें।")
                        .chemicalMr("मॅनकोझेब ७५% WP @ २.५ ग्रॅम/लिटर किंवा अमिस्टार टॉप @ १ मिली/लिटर फवारावे.")
                        .homeEn("Copper vessel sour buttermilk (1L in 15L water) + baking soda 5g/L.")
                        .homeHi("तांबे के बर्तन में रखी खट्टी छाछ (1 लीटर प्रति 15 लीटर पानी) या बेकिंग सोडा 5 ग्राम/लीटर स्प्रे करें।")
                        .homeMr("तांब्याच्या भांड्यातील आंबट ताक (१ लिटर १५ लि. पाण्यात) किंवा बेकिंग सोडा ५ ग्रॅम/लिटर फवारावे.")
                        .precautionsEn("Remove infected lower leaves and irrigate at soil level instead of overhead sprinklers.")
                        .precautionsHi("निचली संक्रमित पत्तियां हटाएं व जड़ के पास सिंचाई करें।")
                        .precautionsMr("खालची रोगट पाने तोडून नष्ट करावीत व तुषार सिंचन टाळावे.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("potato_late_blight").targetCropId("potato").category("vegetables").icon("🥔").sortOrder(5)
                        .cropEn("Potato (Solanum tuberosum)").cropHi("आलू (Potato)").cropMr("बटाटा (Potato)")
                        .diseaseEn("Late Blight (Phytophthora infestans)").diseaseHi("पछेती झुलसा रोग (Late Blight)").diseaseMr("उशिरा येणारा करपा रोग (Late Blight)")
                        .severityLevel("critical").severityEn("Critical / Emergency").severityHi("आपातकालीन / बहुत गंभीर (Emergency)").severityMr("अति धोकादायक (Emergency)")
                        .dosePerLiter(2.5).unit("g").estimatedCostInr(460)
                        .symptomsEn("Water-soaked black lesions at leaf margins with white cottony fungal growth beneath during humid weather.")
                        .symptomsHi("पत्तियों के किनारों पर पानी जैसे काले-कत्थई धब्बे व कोहरे में नीचे सफेद फफूंद की परत।")
                        .symptomsMr("पानांच्या कडांवर काळे डाग व ढगाळ हवेत खालच्या बाजूला पांढरी बुरशी दिसते.")
                        .organicEn("Copper Hydroxide 53.8% DF @ 2g/L or Panchagavya (30 ml/L).")
                        .organicHi("कॉपर हाइड्रोक्साइड @ 2 ग्राम/लीटर या पंचगव्य (30 मिली/लीटर) का स्प्रे करें।")
                        .organicMr("कॉपर हायड्रॉक्साईड @ २ ग्रॅम/लिटर किंवा पंचगव्य (३० मिली/लिटर) फवारावे.")
                        .chemicalEn("Cymoxanil 8% + Mancozeb 64% WP (Curzate) @ 2.5g/L or Dimethomorph 50% WP @ 1g/L.")
                        .chemicalHi("साइमोक्सानिल + मैंकोजेब (कर्जेट) @ 2.5 ग्राम/लीटर या डाइमथॉमोर्फ @ 1 ग्राम/लीटर स्प्रे करें।")
                        .chemicalMr("सायमोक्सॅनिल + मॅनकोझेब (कर्झेट) @ २.५ ग्रॅम/लिटर किंवा डायमेथोमॉर्फ @ १ ग्रॅम/लिटर फवारावे.")
                        .homeEn("Garlic-milk emulsion (50g garlic boiled in 500ml milk, diluted in 15L water) or cow dung filtrate.")
                        .homeHi("लहसुन-दूध का अर्क (50 ग्राम लहसुन + 500 मिली दूध, 15 लीटर पानी में) या गोबर का छना पानी स्प्रे करें।")
                        .homeMr("लसूण-दुधाचा काढा किंवा ताज्या शेणाचे गाळलेले पाणी फवारावे.")
                        .precautionsEn("Spray immediately under foggy overcast weather; destroy rotten seed tubers.")
                        .precautionsHi("कोहरे में छिड़काव बिल्कुल न टालें और सड़े हुए आलू के बीज नष्ट करें।")
                        .precautionsMr("धुके व ढगाळ हवेत फवारणीत विलंब करू नये.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("mustard_white_rust").targetCropId("mustard").category("grains").icon("🟡").sortOrder(6)
                        .cropEn("Mustard (Brassica juncea)").cropHi("सरसों / राई (Mustard)").cropMr("मोहरी (Mustard)")
                        .diseaseEn("White Rust / Blister (Albugo candida)").diseaseHi("सफेद रतुआ / फफोला रोग (White Rust)").diseaseMr("पांढरा तांबेरा / पांढरे फोड (White Rust)")
                        .severityLevel("moderate").severityEn("Moderate").severityHi("मध्यम (Moderate)").severityMr("मध्यम (Moderate)")
                        .dosePerLiter(2.0).unit("g").estimatedCostInr(380)
                        .symptomsEn("Chalky-white raised blisters on leaf undersides and swollen staghead malformed floral shoots.")
                        .symptomsHi("पत्तियों के नीचे सफेद उभरे फफोले और फूलों की टहनियां सूजकर टेढ़ी हो जाती हैं।")
                        .symptomsMr("पानांच्या खाली पांढरे फोड येतात आणि फुलोऱ्याची फांदी जाड व विकृत होते.")
                        .organicEn("Dashparni Arka (10L/acre) or Garlic-Chili cow urine extract (5 ml/L).")
                        .organicHi("दशपर्णी अर्क (10 लीटर/एकड़) या लहसुन-मिर्च गोमूत्र अर्क (5 मिली/लीटर) स्प्रे करें।")
                        .organicMr("दशपर्णी अर्क (१० लिटर/एकर) किंवा लसूण-मिरची गोमूत्र अर्क (५ मिली/लिटर) फवारावे.")
                        .chemicalEn("Metalaxyl 8% + Mancozeb 64% WP (Ridomil MZ) @ 2g/L.")
                        .chemicalHi("मेटालेक्सिल 8% + मैंकोजेब 64% WP (रिडोमिल एमजेड) @ 2 ग्राम/लीटर छिड़कें।")
                        .chemicalMr("मेटालॅक्सिल ८% + मॅनकोझेब ६४% WP (रिडोमिल MZ) @ २ ग्रॅम/लिटर फवारावे.")
                        .homeEn("Dust clean sieved wood ash (15-20 kg/acre) on morning dew or turmeric + cow urine spray.")
                        .homeHi("सुबह ओस में लकड़ी की छनी राख बुरकें या हल्दी + गोमूत्र (50 ग्राम + 1 लीटर प्रति 15L पानी) छिड़कें।")
                        .homeMr("सकाळी दव असताना लाकडाची राख टाकावी किंवा हळद + गोमूत्र फवारावे.")
                        .precautionsEn("Remove and burn malformed staghead shoots outside the field.")
                        .precautionsHi("फूली हुई विकृत टहनियों को काटकर खेत के बाहर जला दें।")
                        .precautionsMr("विकृत झालेल्या फांद्या तोडून शेताबाहेर जाळून टाकाव्यात.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("cotton_curl").targetCropId("cotton").category("fruits").icon("🧶").sortOrder(7)
                        .cropEn("Cotton (Gossypium hirsutum)").cropHi("कपास (Cotton)").cropMr("कापूस (Cotton)")
                        .diseaseEn("Cotton Leaf Curl Virus & Whitefly Vector").diseaseHi("कपास का पत्ती मरोड़ रोग व सफेद मक्खी (CLCuV)").diseaseMr("कापसाचा पाने चुरडणे रोग व पांढरी माशी (CLCuV)")
                        .severityLevel("critical").severityEn("Critical").severityHi("अत्यधिक गंभीर (Critical)").severityMr("अति गंभीर (Critical)")
                        .dosePerLiter(1.25).unit("g").estimatedCostInr(440)
                        .symptomsEn("Upward/downward leaf curling, thickened veins, and enations spread by whiteflies.")
                        .symptomsHi("पत्तियां कटोरी की तरह मुड़ती हैं व नसें फूल जाती हैं; सफेद मक्खी से फैलता है।")
                        .symptomsMr("पाने वाटीसारखी मुरडतात आणि शिरा जाड होतात; पांढऱ्या माशीमुळे प्रसार होतो.")
                        .organicEn("Yellow Sticky Traps (10/acre) + Neem Oil 10,000 PPM @ 2 ml/L.")
                        .organicHi("पीले चिपचिपे कार्ड (10/एकड़) लगाएं + नीम तेल 10,000 PPM @ 2 मिली/लीटर छिड़कें।")
                        .organicMr("पिवळे चिकट सापळे (१०/एकर) व निंबोळी तेल १०,००० PPM @ २ मिली/लिटर फवारावे.")
                        .chemicalEn("Diafenthiuron 50% WP @ 1.25g/L or Pyriproxyfen 10% EC @ 2 ml/L for whiteflies.")
                        .chemicalHi("सफेद मक्खी के लिए डायाफेंथियूरॉन 50% WP @ 1.25 ग्राम/लीटर या पायरीप्रॉक्सीफेन @ 2 मिली/लीटर स्प्रे करें।")
                        .chemicalMr("डायफेंथियुरॉन ५०% WP @ १.२५ ग्रॅम/लिटर किंवा पायरीप्रॉक्सिफेन @ २ मिली/लिटर फवारावे.")
                        .homeEn("Agni-Astra (cow urine, neem, chili, garlic extract) @ 30ml/L.")
                        .homeHi("अग्नि-अस्त्र @ 30 मिली/लीटर पानी में मिलाकर सफेद मक्खी पर छिड़कें।")
                        .homeMr("अग्नीअस्त्र @ ३० मिली/लिटर पाण्यात मिसळून फवारावे.")
                        .precautionsEn("Remove host weeds along bunds and monitor whitefly nymphs beneath leaves.")
                        .precautionsHi("मेड़ों से खरपतवार हटाएं व पत्तियों के निचले हिस्से की जांच करें।")
                        .precautionsMr("बांधावरील तण नष्ट करावे आणि पानांच्या खालची बाजू तपासावी.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("chili_curl").targetCropId("chili").category("vegetables").icon("🌶️").sortOrder(8)
                        .cropEn("Chili / Pepper (Capsicum annuum)").cropHi("मिर्च (Chili / Pepper)").cropMr("मिरची (Chili / Pepper)")
                        .diseaseEn("Chili Leaf Curl & Thrips/Mites (Churra-Murra)").diseaseHi("मिर्च का मरोड़िया रोग / चुर्रा-मुर्रा (Thrips & Mites)").diseaseMr("मिरचीवरील चुरडा-मुरडा व बोकड्या रोग (Thrips/Mites)")
                        .severityLevel("critical").severityEn("High").severityHi("गंभीर (High)").severityMr("गंभीर (High)")
                        .dosePerLiter(1.5).unit("ml").estimatedCostInr(390)
                        .symptomsEn("Boat-shaped upward curling (Thrips) or downward elongated curling (Mites) causing flower drop.")
                        .symptomsHi("पत्तियां ऊपर या नीचे मुड़कर चुर्रा-मुर्रा हो जाती हैं और फूल झड़ जाते हैं।")
                        .symptomsMr("पाने वर किंवा खाली मुरडून झाडाची वाढ खुंटते आणि फुले गळतात.")
                        .organicEn("Blue & Yellow Sticky Traps + Agni-Astra or Lecanicillium lecanii @ 5g/L.")
                        .organicHi("नीले-पीले स्टिकी ट्रैप लगाएं + अग्नि अस्त्र या लेकानीसिलियम @ 5 ग्राम/लीटर छिड़कें।")
                        .organicMr("निळे-पिवळे चिकट सापळे लावावेत व लेकॅनोसिलियम @ ५ ग्रॅम/लिटर फवारावे.")
                        .chemicalEn("Fipronil 5% SC @ 2 ml/L (Thrips) or Spiromesifen 22.9% SC (Oberon) @ 1 ml/L (Mites).")
                        .chemicalHi("फिप्रोनिल 5% SC @ 2 मिली/लीटर (थ्रिप्स) या ओबेरॉन @ 1 मिली/लीटर (माइट्स) स्प्रे करें।")
                        .chemicalMr("फिप्रोनिल ५% SC @ २ मिली/लिटर किंवा ओबेरॉन @ १ मिली/लिटर फवारावे.")
                        .homeEn("Copper-pot sour buttermilk (500ml) + 5g hing per 15L pump twice at 5-day intervals.")
                        .homeHi("तांबे की खट्टी छाछ (500 मिली) + 5 ग्राम हींग 15 लीटर पानी में मिलाकर छिड़कें।")
                        .homeMr("तांब्याच्या भांड्यातील ताक (५०० मिली) + ५ ग्रॅम हिंग १५ लिटर पाण्यात फवारावे.")
                        .precautionsEn("Rotate insecticide chemical groups so thrips/mites do not build resistance.")
                        .precautionsHi("एक ही दवा बार-बार न डालें, दवा ग्रुप बदलते रहें।")
                        .precautionsMr("कीड प्रतिकार टाळण्यासाठी औषध बदलून फवारणी करावी.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("onion_purple_blotch").targetCropId("onion").category("vegetables").icon("🧅").sortOrder(9)
                        .cropEn("Onion (Allium cepa)").cropHi("प्याज (Onion)").cropMr("कांदा (Onion)")
                        .diseaseEn("Purple Blotch (Alternaria porri)").diseaseHi("प्याज का बैंगनी धब्बा रोग (Purple Blotch)").diseaseMr("कांद्यावरील जांभळा करपा रोग (Purple Blotch)")
                        .severityLevel("critical").severityEn("High").severityHi("गंभीर (High)").severityMr("गंभीर (High)")
                        .dosePerLiter(1.0).unit("ml").estimatedCostInr(380)
                        .symptomsEn("Sunken elliptical spots turning reddish-purple with yellow margins; leaves break at spots.")
                        .symptomsHi("पत्तियों पर लंबे बैंगनी-कत्थई धब्बे व पीले किनारे; पत्तियां बीच से टूटकर झुक जाती हैं।")
                        .symptomsMr("पानांवर लांबट जांभळे डाग पडून पाने मधोमध मोडतात.")
                        .organicEn("Trichoderma harzianum @ 5g/L + agricultural sticker in morning.")
                        .organicHi("ट्राइकोडर्मा हरजिएनम @ 5 ग्राम/लीटर + चिपको (स्टीकर) मिलाकर छिड़कें।")
                        .organicMr("ट्रायकोडर्मा @ ५ ग्रॅम/लिटर + स्टिकरसह सकाळी फवारावे.")
                        .chemicalEn("Difenoconazole 25% EC (Score) @ 1 ml/L or Nativo @ 0.7g/L with sticker.")
                        .chemicalHi("डिफेनोकोनाजोल (स्कोर) @ 1 मिली/लीटर या नेटिवो @ 0.7 ग्राम/लीटर स्टीकर के साथ स्प्रे करें।")
                        .chemicalMr("स्कोर @ १ मिली/लिटर किंवा नेटिव्हो @ ०.७ ग्रॅम/लिटर स्टिकरसह फवारावे.")
                        .homeEn("1L sour buttermilk + 10ml mild soap sticker in 15L water.")
                        .homeHi("1 लीटर खट्टी छाछ + थोड़ा स्टीकर 15 लीटर पानी में मिलाकर छिड़कें।")
                        .homeMr("१ लिटर आंबट ताक + स्टिकर १५ लिटर पाण्यात मिसळून फवारावे.")
                        .precautionsEn("Always mix sticker (0.5 ml/L) because onion leaves have a waxy surface.")
                        .precautionsHi("प्याज की चिकनी पत्तियों पर दवा रोकने के लिए स्टीकर ज़रूर मिलाएं।")
                        .precautionsMr("कांद्याच्या पानांवर औषध चिकटण्यासाठी स्टिकर अवश्य वापरावा.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("soybean_rust").targetCropId("soybean").category("grains").icon("🌱").sortOrder(10)
                        .cropEn("Soybean (Glycine max)").cropHi("सोयाबीन (Soybean)").cropMr("सोयाबीन (Soybean)")
                        .diseaseEn("Asian Soybean Rust (Phakopsora pachyrhizi)").diseaseHi("सोयाबीन का रतुआ रोग (Soybean Rust)").diseaseMr("सोयाबीनवरील तांबेरा रोग (Soybean Rust)")
                        .severityLevel("critical").severityEn("Critical").severityHi("अत्यधिक गंभीर (Critical)").severityMr("अति तीव्र (Critical)")
                        .dosePerLiter(2.0).unit("ml").estimatedCostInr(340)
                        .symptomsEn("Tiny reddish-brown rust pustules on undersides of lower leaves causing premature leaf drop.")
                        .symptomsHi("नीचे की पत्तियों पर छोटे भूरे-कत्थई दानेदार फफोले और समय से पहले पत्तियां झड़ना।")
                        .symptomsMr("खालच्या पानांवर बारीक तपकिरी फोड येऊन पाने अकाली गळतात.")
                        .organicEn("Jeevamrut (200L/acre) or NSKE 5% @ 50 ml/L.")
                        .organicHi("जीवामृत (200 लीटर/एकड़) या नीम बीज अर्क NSKE 5% @ 50 मिली/लीटर छिड़कें।")
                        .organicMr("जीवामृत (२०० लि./एकर) किंवा निंबोळी अर्क ५% @ ५० मिली/लिटर फवारावे.")
                        .chemicalEn("Hexaconazole 5% EC (Contaf) @ 2 ml/L or Picoxystrobin + Propiconazole @ 1.5 ml/L.")
                        .chemicalHi("हेक्साकोनाजोल 5% EC @ 2 मिली/लीटर या गैलीलियो वे @ 1.5 मिली/लीटर स्प्रे करें।")
                        .chemicalMr("हेक्झाकोनेझोल ५% EC @ २ मिली/लिटर किंवा गॅलिलियो वे @ १.५ मिली/लिटर फवारावे.")
                        .homeEn("200L Jeevamrut or 2L cow urine + 100g turmeric in 100L water per acre.")
                        .homeHi("2 लीटर गोमूत्र + 100 ग्राम कच्ची हल्दी 100 लीटर पानी में मिलाकर प्रति एकड़ स्प्रे करें।")
                        .homeMr("२ लिटर गोमूत्र + १०० ग्रॅम हळद १०० लिटर पाण्यात फवारावे.")
                        .precautionsEn("Cover the lower canopy thoroughly where rust infections begin.")
                        .precautionsHi("निचली पत्तियों पर अच्छी तरह छिड़काव पहुंचाएं।")
                        .precautionsMr("खालच्या पानांवर औषध व्यवस्थित पोहोचेल याची खात्री करावी.")
                        .build(),

                PlantDiseaseCatalog.builder()
                        .diseaseKey("mango_powdery_mildew").targetCropId("mango").category("fruits").icon("🥭").sortOrder(11)
                        .cropEn("Mango (Mangifera indica)").cropHi("आम (Mango)").cropMr("आंबा (Mango)")
                        .diseaseEn("Powdery Mildew & Anthracnose (Oidium mangiferae)").diseaseHi("आम का खर्रा रोग व चूर्णिल आसिता (Powdery Mildew)").diseaseMr("आंब्यावरील भुरी व करपा रोग (Powdery Mildew)")
                        .severityLevel("moderate").severityEn("Moderate").severityHi("मध्यम (Moderate)").severityMr("मध्यम (Moderate)")
                        .dosePerLiter(1.5).unit("ml").estimatedCostInr(310)
                        .symptomsEn("White powdery fungal dusting on mango panicles, tender leaves, and young fruits causing flower drop.")
                        .symptomsHi("बौर व छोटे फलों पर सफेद पाउडर जैसा फफूंद जमना और फूलों का झड़ना।")
                        .symptomsMr("मोहरावर व कोवळ्या फळांवर पांढऱ्या पिठासारखी बुरशी पसरून मोहोर गळतो.")
                        .organicEn("Wettable Sulfur 80% WDG @ 3g/L or Cow Urine + Wood Ash extract (10 ml/L).")
                        .organicHi("घुलनशील सल्फर 80% @ 3 ग्राम/लीटर या गोमूत्र + राख का अर्क छिड़कें।")
                        .organicMr("पाण्यात विरघळणारे गंधक ८०% @ ३ ग्रॅम/लिटर किंवा गोमूत्र + राख अर्क फवारावे.")
                        .chemicalEn("Dinocap 48% EC (Karathane) @ 1 ml/L or Hexaconazole 5% SC @ 1.5 ml/L.")
                        .chemicalHi("डायनोकैप 48% EC @ 1 मिली/लीटर या हेक्साकोनाजोल 5% SC @ 1.5 मिली/लीटर छिड़कें।")
                        .chemicalMr("डायनोकॅप ४८% EC @ १ मिली/लिटर किंवा हेक्झाकोनेझोल ५% SC @ १.५ मिली/लिटर फवारावे.")
                        .homeEn("Dust sieved wood ash or spray 10% raw cow milk solution (1.5L in 15L water) on panicles.")
                        .homeHi("सुबह बौर पर राख बुरकें या 10% कच्चे गाय के दूध का घोल स्प्रे करें।")
                        .homeMr("सकाळी मोहरावर लाकडाची राख टाकावी किंवा १०% कच्चे दूध फवारावे.")
                        .precautionsEn("Avoid spraying insecticides during full bloom to protect honeybee pollinators.")
                        .precautionsHi("पूर्ण बौर खिलते समय कीटनाशक न डालें ताकि मधुमक्खियों द्वारा परागण सुरक्षित रहे।")
                        .precautionsMr("मोहर फुललेला असताना मधमाश्यांच्या रक्षणासाठी कीटकनाशक फवारू नये.")
                        .build()
        );
        catalogRepository.saveAll(defaults);
    }
}
