package com.example.heartdiseasepredictor

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class MainActivity : AppCompatActivity() {

    private lateinit var tflite: Interpreter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Load the TFLite model
        try {
            tflite = Interpreter(loadModelFile())
        } catch (e: Exception) {
            Toast.makeText(this, "Model loading failed: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }

        // Input fields
        val ageInput = findViewById<EditText>(R.id.ageInput)
        val sexInput = findViewById<EditText>(R.id.sexInput)
        val cpInput = findViewById<EditText>(R.id.cpInput)
        val cholInput = findViewById<EditText>(R.id.cholInput)
        val thalachInput = findViewById<EditText>(R.id.thalachInput)
        val exangInput = findViewById<EditText>(R.id.exangInput)
        val thalInput = findViewById<EditText>(R.id.thalInput)

        val predictBtn = findViewById<Button>(R.id.predictBtn)
        val resultTextView = findViewById<TextView>(R.id.resultTextView)

        predictBtn.setOnClickListener {
            try {
                // Parse user input and validate
                val input = floatArrayOf(
                    ageInput.text.toString().toFloat(),
                    sexInput.text.toString().toFloat(),
                    cpInput.text.toString().toFloat(),
                    cholInput.text.toString().toFloat(),
                    thalachInput.text.toString().toFloat(),
                    exangInput.text.toString().toFloat(),
                    thalInput.text.toString().toFloat()
                )

                // Prepare input/output arrays for the model
                val inputArray = arrayOf(input)
                val output = Array(1) { FloatArray(1) }

                // Run the model
                tflite.run(inputArray, output)

                // Interpret the result
                val prediction = output[0][0]
                val result = if (prediction > 0.5f) "HIGH" else "LOW"  // Fixed logic

                resultTextView.text = "Prediction: $result RISK\nScore: ${"%.4f".format(prediction)}"

                // Navigate to ResultActivity with the result
                val intent = Intent(this, ResultActivity::class.java)
                intent.putExtra("risk", result)
                startActivity(intent)

            } catch (e: Exception) {
                resultTextView.text = "⚠️ Please enter all fields correctly."
            }
        }
    }

    // Load the model from assets
    private fun loadModelFile(): MappedByteBuffer {
        val fileDescriptor = assets.openFd("heart_model.tflite")
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
    }

    // Close interpreter when done
    override fun onDestroy() {
        tflite.close()
        super.onDestroy()
    }
}
