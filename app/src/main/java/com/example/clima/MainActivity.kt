package com.example.clima

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.clima.databinding.ActivityMainBinding
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
   private lateinit var binding: ActivityMainBinding
   private val apiKey =  "74060f18af8f8f362bed995320c8f78a"
    private val baseUrl = "https://api.openweathermap.org/data/2.5/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btBuscar.setOnClickListener {
            val ciudad = binding.etCiudad.text.toString().trim()
            if (ciudad.isNotEmpty()){
                buscarClima(ciudad)
            } else {
                Toast.makeText(this, "Ingresa una ciudad", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun buscarClima(ciudad : String){
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApi ::class.java)

        api.getClima(ciudad, apiKey).enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                if (response.isSuccessful) {
                    val data = response.body()!!
                    val temp = data.main.temp.toInt()
                    val sensacion = data.main.feels_like.toInt()
                    val humedad = data.main.humidity
                    val viento = data.wind.speed
                    val descripcion = data.weather[0].description
                    val nombre = "${data.name}, ${data.sys.country}"

                    binding.tvTemperatura.text = "$temp°"
                    binding.tvCiudad.text = nombre
                    binding.TvDescripcion.text = descripcion
                    binding.tvHumedad.text = "$humedad%"
                    binding.tvViento.text = "$viento km/h"
                    binding.tvSensacion.text = "$sensacion°"
                } else {
                    Toast.makeText(this@MainActivity, "Ciudad no encontrada", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        })
    }

}