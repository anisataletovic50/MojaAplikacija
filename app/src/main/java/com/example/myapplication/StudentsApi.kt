package com.example.myapplication

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.internal.ignoreIoExceptions
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

// Putanja do fajla, relativno na BASE_URL. U Dijelu 5 mijenjate samo ovo.
const val STUDENTS_PATH = "api/students.json"

// Šta tražimo od servera. Kod koji šalje zahtjev piše Retrofit sam.
interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

// Jedan Retrofit za cijelu aplikaciju
object Network {
    private const val BASE_URL =
        "https://raw.githubusercontent.com/anisataletovic50/rmas_api/main/"

    val json = Json { ignoreUnknownKeys=true }

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}

/*
 * Zadatak 12 – sabotaže (Json { } i photoUrl: String, bez popravki)
 *
 * Fajl             | Predviđam                 | Desilo se
 * -----------------|---------------------------|---------------------------------------------
 * extra_field.json | greška na ekranu          | greška na ekranu, SerializationException (nepoznat ključ hobby)
 * no_photo.json    | greška na ekranu          | greška na ekranu, SerializationException (fali photoUrl)
 * null_name.json   | greška na ekranu          | greška na ekranu, SerializationException (name je null)
 * wrong_type.json  | greška na ekranu          | greška na ekranu, SerializationException (id "one" nije broj)
 * broken.json      | greška na ekranu          | greška na ekranu, SerializationException (pokvaren JSON)
 * bad_image.json   | lista                     | lista, jedan student ima crvenkast krug, nema izuzetka
 * missing.json     | greška na ekranu          | greška "Server error: 404.", HttpException
  * bad_image.json   | lista                     | lista, jedan student ima crvenkast krug, nema izuzetka
 * missing.json     | greška na ekranu          | greška "Server error: 404.", HttpException
 *
 * Zadatak 13 – popravljeno: extra_field.json i no_photo.json sada prikazuju listu
 * (Json { ignoreUnknownKeys = true } i photoUrl: String? = null).
 *
 * Za koje sabotaže je ispravno prikazati grešku?
 * Za null_name, wrong_type i broken. Tu su podaci neupotrebljivi: nema imena, id nije broj,
 * a pokvaren JSON se ne može pročitati, pa korisniku ne možemo pokazati ništa smisleno.
 * Za missing (404) greška je također ispravna jer fajl ne postoji.
 * Višak ključa (hobby) i slika koja fali ne smiju sakriti listu, jer korisnik i dalje dobija
 * sve što mu treba. Ako slika ne stigne (bad_image), lista se prikazuje, a taj student
 * dobije crveni krug.
 *
 * */

// Predvidi Zadatak 11: Bez deleteAllExcept na ekranu ostaje 8 studenata, jer @Upsert samo ubacuje
// i mijenja, a nikad ne briše. Poslije popravke ostaju samo oni iz fajla.

// Predvidi Zadatak 12: Za razliku od Lab 7, ekran se ne pretvara u praznu grešku. Zadnja dobra lista ostaje
// vidljiva, a iznad nje se crveno piše "Unexpected data from the server. Showing saved students."
// Razlog: baza je izvor istine, a refresh() je pao prije upisa pa se baza nije promijenila.