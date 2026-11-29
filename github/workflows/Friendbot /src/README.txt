FRIEND BOT - Minecraft Forge 1.12.2

JAR NASIL ALINIR (bilgisayarında, JDK 8 gerekli):
1) https://files.minecraftforge.net -> 1.12.2 -> Mdk indir ve bir klasöre çıkar.
2) Bu zip'teki "src" klasörünü ve "build.gradle" dosyasını MDK klasörüne kopyala
   (MDK'daki eski src, build.gradle ve CREDITS/README dosyalarının üstüne yaz).
3) Terminalde:  gradlew setupDecompWorkspace   (ilk seferde, uzun sürer)
                gradlew build
4) Jar:  build/libs/friendbot-1.0.jar  -> mods klasörüne at.

KULLANIM:
- Yaratıcı modda spawn egg (pembe/siyah) ya da  /friend spawn
- /friend name <ad>   /friend remove
- Chat'te yaz: yakınındaysa (16 blok) cevap verir, adını yazarsan her yerden.
- Her 3-7 dakikada bir kendiliğinden "evde ne yaptığını" yazar.

NOTLAR:
- Skin: src/main/resources/assets/friendbot/textures/entity/friend.png
- Kollar ince (Alex) ise RenderFriendBot.java içinde ModelPlayer(0.0F, true) yap.
- Cevaplar src/main/java/com/friendbot/ChatBrain.java içinde, istediğin gibi düzenle.
