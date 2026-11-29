package com.friendbot;

import java.util.*;

/** İnternetsiz, kural tabanlı sohbet motoru. Asık suratlı ama yardımsever. */
public class ChatBrain {
    private static final Random R = new Random();
    private static final Map<String, String> LAST = new HashMap<String, String>();
    private static final Map<String, Integer> ANNOY = new HashMap<String, Integer>();

    private static final String[] ACT = {
        "mutfakta yemek yapıyorum, ocakta makarna kaynıyor",
        "ders çalışıyorum, kafam gitti",
        "çay demledim, bardakla oturuyorum",
        "annemle çamaşırları katlıyorum",
        "odayı topluyorum, ortalık felaket",
        "dizi izliyorum, arada buraya bakıyorum",
        "kardeşimle bilgisayar yüzünden kavga ediyorum",
        "bulaşık yıkıyorum, ellerim sabunlu",
        "kahve yapıyorum, uykum var",
        "yatağımda yan gelip yatıyorum, kalkasım yok",
        "balkonda hava alıyorum, hava çok soğuk",
        "babamın telefonuna bakıyorum, bir şey bozulmuş"
    };

    private static final String[] AMBIENT = {
        "Ya annem yine bir şey istedi, 2 dk afk olabilirim.",
        "Çay koydum, soğumadan içmem lazım.",
        "Of, ödevim var ama buradayım, sorma.",
        "Yemek kokusu geliyor mutfaktan, acıktım.",
        "Kardeşim yine kapıya vuruyor, rahat yok.",
        "Evde herkes bir şeyle uğraşıyor, ben de buradayım.",
        "Hava çok soğuk, battaniyeye sarıldım.",
        "Bu oyun ne ara bu kadar sardı ya.",
        "Birazdan bulaşıklara bakmam lazım, ağır geliyor.",
        "Birisi bir şey sorsun, sıkıldım."
    };

    private static final String[][] TIPS = {
        {"elmas", "Elmas için y=5 ile 12 arası katmanlarda demir kazmayla mağara kaz. Lav var, dikkat et."},
        {"demir", "Demir 0-63 arası her yerde çıkar, mağaralarda bol. Fırında eritirsin."},
        {"komur", "Kömür her yerde, dağ yamaçlarında yüzeyde bile bulursun."},
        {"altin", "Altın y=32'nin altında çıkar, mesa biyomunda ise çok bol."},
        {"obsidyen", "Obsidyen için su akıtılmış lavın durgun haline elmas kazmayla vur."},
        {"nether", "Nether portalı 4x5 obsidyenle yapılır, köşeler boş olabilir. Çakmakla yak. Yanına yiyecek ve ucuz kılıç al."},
        {"portal", "Portal 4x5 obsidyen, içini çakmakla yakarsın."},
        {"ender", "Ender gözü: blaze tozu + ender incisi. Gözleri atıp kaleyi bulursun, sonra End'e geçersin."},
        {"ejderha", "Ejderha için bol ok, yatak (End'de patlatma için) ve elmas kılıç al. Önce kristalleri kır."},
        {"kilic", "Kılıç: 2 malzeme dikey, altında 1 çubuk. Elmas kılıç için 2 elmas."},
        {"kazma", "Kazma: üst sıra 3 malzeme, ortada altta 2 çubuk."},
        {"crafting", "Crafting masası: 4 tahta, 2x2 şeklinde."},
        {"masa", "Crafting masası: 4 tahta, 2x2 şeklinde."},
        {"firin", "Fırın: 8 kırıktaş, ortası boş çerçeve."},
        {"yatak", "Yatak: 3 yün üstte, 3 tahta altta. Gece uyuyup sabaha atlarsın."},
        {"tarla", "Tarla için çapayla toprağı sür, tohum ek, yakında su olsun. Buğday büyüyünce ekmek yaparsın."},
        {"sığınak", "Sığınak: ilk gece bir çukur kaz veya taştan kutu yap, içine meşale koy."},
        {"siginak", "Sığınak: ilk gece bir çukur kaz veya taştan kutu yap, içine meşale koy."},
        {"ev", "Ev yaparken önce zemini koy, duvarları çek, çatıyı kapat, içine meşale koy ki canavar çıkmasın."},
        {"canavar", "Canavar çıkmasın istiyorsan her yere meşale koy, ışık seviyesi yüksek olsun."},
        {"creeper", "Creeper'a yaklaşma, vur geri çekil, patlamadan uzak dur."},
        {"zombi", "Zombiler gece çıkar, kılıçla vur ve kapıyı kapat."},
        {"enchant", "Büyü masası için 4 obsidyen, 1 kitap, 2 elmas. Etrafına kitaplık koyarsan seviyeler artar, lapis lazım."},
        {"buyu", "Büyü masası için 4 obsidyen, 1 kitap, 2 elmas. Etrafına kitaplık koyarsan seviyeler artar."},
        {"koylu", "Köylülerle zümrüt karşılığı takas yapabilirsin. Meslek bloklarına yakın dur."},
        {"at", "Ata binmek için önce ehlileştir, boş elle sürekli bin. Eyerle yönetirsin."},
        {"kopek", "Köpek için kurt bul, kemik ver, kalpler çıkınca ehlileşir."},
        {"yemek", "Yemek için ekmek yap ya da koyun öldürüp pişir. Biftek en iyisi."},
        {"hayatta kal", "İlk gün odun topla, alet yap, gece olmadan sığınak bul. Gerisi kolay."}
    };

    static String norm(String s) {
        s = s.toLowerCase(new Locale("tr", "TR"));
        s = s.replace('ı', 'i').replace('ş', 's').replace('ğ', 'g').replace('ü', 'u')
                .replace('ö', 'o').replace('ç', 'c').replace('â', 'a').replace('î', 'i').replace('û', 'u');
        s = s.replaceAll("[^a-z0-9? ]", " ");
        s = s.replaceAll("(.)\\1{2,}", "$1$1");
        return s.replaceAll("\\s+", " ").trim();
    }

    private static String pick(String... a) { return a[R.nextInt(a.length)]; }

    private static boolean c(String n, String... phrases) {
        for (String p : phrases) if (n.contains(p)) return true;
        return false;
    }

    private static boolean w(Set<String> t, String... words) {
        for (String x : words) if (t.contains(x)) return true;
        return false;
    }

    public static String activity() {
        long slot = System.currentTimeMillis() / (15L * 60 * 1000);
        return ACT[(int) (slot % ACT.length)];
    }

    public static String ambient() { return pick(AMBIENT); }

    public static String reply(String player, String raw, String botName) {
        String n = norm(raw);
        String nameN = norm(botName);
        if (!nameN.isEmpty()) n = n.replace(nameN, " ").replaceAll("\\s+", " ").trim();
        if (n.isEmpty()) return pick("Efendim?", "Hı, söyle.", "Bana mı yazdın?");

        String last = LAST.get(player);
        LAST.put(player, n);
        if (n.equals(last)) {
            return pick("Aynı şeyi tekrar yazma, gördüm.", "Duydum, ikinci kez yazmana gerek yok.", "Yine mi aynı şey? Tamam, anladım.");
        }

        Set<String> t = new HashSet<String>(Arrays.asList(n.split(" ")));
        int annoy = ANNOY.containsKey(player) ? ANNOY.get(player) : 0;

        // küfür / hakaret
        if (c(n, "aptal", "salak", "gerizekali", "mal sin", "bok ", "siktir", "amk", "aq ") || w(t, "mal", "aq", "amk")) {
            ANNOY.put(player, annoy + 1);
            if (annoy >= 2) return pick("Bak bıktım artık, böyle konuşacaksan yazma.", "Üçüncü kez söylüyorum, ağzını topla.");
            return pick("Ağzını topla, yoksa konuşmam seninle.", "Gerek yok böyle konuşmaya.", "Ya kaba olma, ben sana bir şey yapmadım.");
        }

        // selam
        if (w(t, "selam", "slm", "merhaba", "mrb", "hey", "sa", "selamlar", "meraba") || c(n, "selamun aleyk")) {
            return pick("Selam.", "Hı, selam. Ne var?", "Merhaba, buyur.", "Aleyküm selam, bir şey mi lazım?");
        }
        if (c(n, "gunaydin")) return pick("Günaydın... daha yeni kalktım ya.", "Günaydın, kahvem bitmeden konuşma ne olur.");
        if (c(n, "iyi geceler", "iyi aksam")) return pick("İyi geceler, ben de az sonra yatarım.", "Sana da, uykum geldi zaten.");

        // nasılsın
        if (c(n, "naber", "nasilsin", "ne haber", "nasil gidiyor", "iyi misin", "keyfin")) {
            return pick("İdare ediyor, ya sen?", "Yorgunum biraz ama iyiyim, sen?", "Ne olsun, yine evdeyim. Sen nasılsın?", "Fena değil. Sen?");
        }

        // ne yapıyorsun
        if (c(n, "ne yapiyorsun", "napiyorsun", "napiyon", "ne yapiyon", "nerdesin", "neredesin", "ne is yapiyor", "napıyon")) {
            String a = activity();
            return pick("Şu an " + a + ". Sen?", "Evdeyim, " + a + ".", "Bir şey yapmıyorum diyecektim ama " + a + ".");
        }

        // isim
        if (c(n, "adin ne", "ismin ne", "kimsin", "adin kim", "ismin ne")) {
            return pick("Ben " + botName + ". Sen kimsin?", botName + ", yazıyor zaten üstümde.");
        }

        // bot mu?
        if (c(n, "bot musun", "bot mu", "yapay zeka", "gercek misin", "insan misin", "robot")) {
            return pick("Sence? Bot olsam bu kadar asık olur muydum?", "Ya bu soruyu herkes soruyor, yeter.", "Evdeyim işte, ne bileyim ben.");
        }

        // saat
        if (c(n, "saat kac")) {
            return "Saat " + new java.text.SimpleDateFormat("HH:mm").format(new Date()) + " civarı, telefonda bakıyorum.";
        }

        // şaka
        if (c(n, "saka yap", "fikra", "komik bir sey")) {
            return pick("Creeper neden okula gitmez? Çünkü sınavda patlıyor. Gülme, kötü.", "Zombi neden yalnız? Çünkü ona yaklaşan kalmıyor. Tamam, geç.");
        }

        // teşekkür
        if (c(n, "tesekkur", "sagol", "eyvallah", "saol", "tskler", "tesekur")) {
            return pick("Bir şey değil.", "Rica ederim, ama her zaman böyle olmaz.", "Neyse, iyi oldu.");
        }

        // veda
        if (c(n, "gorusuruz", "hoscakal", "gidiyorum", "gule gule", "bye") || w(t, "bb", "bay")) {
            return pick("Tamam, görüşürüz.", "Git bakalım, ben burada kalıyorum.", "Hadi, kendine iyi bak.");
        }

        // can sıkıntısı
        if (c(n, "sikildim", "canim sikkin", "can sikintisi")) {
            return pick("Maden gezisine çıkalım mı? Kazarken geçer.", "Ya ben de sıkıldım. Bir şey inşa edelim istersen.");
        }

        // yemek/ev gündelik
        if (c(n, "acikt", "ne yedin", "yemek yedin")) {
            return pick("Ben de açım, anneme sorsam yemek çıkar belki.", "Yarım makarna yedim, aç kaldım.");
        }
        if (c(n, "okul", "ders", "odev", "sinav")) {
            return pick("Sorma, ödevlerim üst üste bindi.", "Okul beni bitirdi, bir de bunu açma.");
        }

        // takip / gel
        if (c(n, "yanima gel", "gel buraya", "takip et")) {
            return pick("Geliyorum, bağırma.", "Zaten arkandayım, bak.");
        }

        // arkadaşlık
        if (c(n, "arkadas olalim", "arkadasim ol", "sevgilin")) {
            return pick("Arkadaşız zaten, yapışma yeter.", "Olur, ama beni fazla zorlama.");
        }

        // ipuçları
        boolean help = c(n, "yardim", "nasil yapilir", "nasil yapar", "nerede bulunur", "nerde bulurum", "nasil");
        for (String[] tip : TIPS) {
            String key = norm(tip[0]);
            if (key.length() <= 3 ? t.contains(key) : n.contains(key)) {
                return pick("Of tamam, anlatayım: ", "Bilmiyor musun, neyse: ", "Hı, bak şöyle: ") + tip[1];
            }
        }
        if (help) {
            return pick("Neye yardım lazım? Açık yaz, tahmin edemem.", "Tamam yardım ederim, ne yapmaya çalışıyorsun?");
        }

        // kısa tepkiler
        if (w(t, "evet", "tamam", "ok", "olur", "he")) return pick("Hı hı.", "Tamam.", "Peki.");
        if (w(t, "hayir", "yok", "yo")) return pick("Neyse.", "Peki, nasıl istersen.");
        if (w(t, "lol", "haha", "ahah", "xd")) return pick("Neye güldün?", "Hı, komikmiş.");

        // genel
        boolean q = raw.contains("?");
        if (q) {
            return pick("Bilmiyorum ya, açıkça sor.", "Bu soruyu biraz açar mısın?", "Hmm, emin değilim, sen ne düşünüyorsun?", "Bunu sonra düşünelim, şimdi kafam dolu.");
        }
        return pick("Hı, ne diyeyim şimdi.", "Anlıyorum.", "Hmm.", "Öyle mi, anlat bakalım.", "Neyse, başka ne var?");
    }
}
