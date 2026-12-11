# ArmorHide

Plugin Paper 26.3 (Java 25) untuk menyembunyikan armor dari pemain lain.

## Command

| Command | Fungsi |
|---|---|
| `/off helmet` | sembunyikan helmet |
| `/off chestplate` | sembunyikan chestplate |
| `/off leggings` | sembunyikan leggings (ejaan `laggings` juga diterima) |
| `/off boots` | sembunyikan boots |
| `/off all` | sembunyikan semuanya |
| `/on <slot>` | tampilkan lagi (slot sama seperti di atas) |

Permission: `armorhide.use` (default: semua player).

## Cara kerja

Plugin mencegat packet `ENTITY_EQUIPMENT` (lewat PacketEvents). Kalau slot armor
seorang player di-off, itemnya diganti kosong di packet yang dikirim ke pemain
lain. Item asli di inventory tidak berubah, jadi proteksi dan durability tetap
normal. Karena Geyser menerjemahkan packet Java, pemain Bedrock juga ikut
tidak melihat armor yang di-off. Pengaturan tersimpan permanen per player
(PersistentDataContainer).

Catatan: slot chestplate juga mencakup elytra.

Opsi `hide-self` di `plugins/ArmorHide/config.yml` (default `true`): armor yang di-off juga tidak tergambar di badan kamu sendiri (third person dan preview player di inventory). Ikon 2D di slot armor tetap ada. Set `false` kalau cuma mau disembunyikan dari pemain lain.

## Build

Butuh JDK 25 dan Gradle 9.x:

    gradle build

Hasil: `build/libs/ArmorHide-1.0.0.jar`.

Atau upload repo ini ke GitHub: workflow `.github/workflows/build.yml` akan
build otomatis, lalu jar-nya bisa diunduh dari tab Actions > Artifacts.

## Install

1. Taruh `ArmorHide-x.y.z.jar` dan PacketEvents (2.14.0 atau lebih baru, versi Spigot) di folder `plugins/`.
2. Restart server.

Versi Paper dan PacketEvents bisa diganti di `gradle.properties`.
