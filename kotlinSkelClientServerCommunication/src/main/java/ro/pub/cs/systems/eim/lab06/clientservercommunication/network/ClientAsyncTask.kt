package ro.pub.cs.systems.eim.lab06.clientservercommunication.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import ro.pub.cs.systems.eim.lab06.clientservercommunication.general.Constants
import ro.pub.cs.systems.eim.lab06.clientservercommunication.general.Utilities.getReader
import java.io.IOException
import java.net.Socket
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ClientAsyncTask(private val serverMessageTextView: TextView) {

    // TODO
    // - declare an ExecutorService field named executorService
    private var executorService: ExecutorService? = null
    // - declare a Handler field named mainHandler
    private var mainHandler: Handler? = null

    init {
        // TODO
        // - initialize executorService with Executors.newSingleThreadExecutor()
         executorService = Executors.newSingleThreadExecutor()

        // - initialize mainHandler with new Handler(Looper.getMainLooper())
         mainHandler = Handler(Looper.getMainLooper())
    }

    fun execute(serverAddress: String, serverPort: String) {
        // TODO
        // - clear the content of serverMessageTextView on the UI thread
        //   using mainHandler?.post() with a lambda that calls setText("")
        // Example: mainHandler?.post { serverMessageTextView.setText("") }
        mainHandler?.post { serverMessageTextView.text = "" }



        // TODO 
        // - execute the network operation on a background thread using executorService?.execute()
        //   Inside the lambda:
        //   - declare a Socket variable initialized to null
        //   - in a try block:
        //     * parse serverPort to int using toInt()
        //     * create a new Socket with serverAddress and port
        //     * log the connection opened (use Constants.TAG and Log.v)
        //     * get a BufferedReader using Utilities.getReader(socket)
        //     * while the line read is not null:
        //       - capture the current line in a variable
        //       - post to mainHandler to append the line + "\n" to serverMessageTextView
        //   - in a catch block for IOException:
        //     * log the exception (use Constants.TAG and Log.e)
        //   - in a finally block:
        //     * try to close the socket if it's not null
        //     * log "Connection closed" (use Constants.TAG and Log.v)
        //     * catch IOException and log it
        // Example structure:
         executorService?.execute {
             var socket: Socket? = null
             try {
                 val port = serverPort.toInt()
                 socket = Socket(serverAddress, port)
                 Log.v(Constants.TAG, "Connection opened with ${socket.inetAddress}:${socket.localPort}")

                 val bufferedReader = getReader(socket)
                 var currentLine: String?
                 while(bufferedReader.readLine().also { currentLine = it } != null) {
                     val line = currentLine
                     mainHandler?.post { serverMessageTextView.append("$line\n") }
                 }


             } catch (ioException: IOException) {
                 Log.e(Constants.TAG, "An exception has occurred: ${ioException.message}")

             } finally {
                 try {
                     socket?.close()
                     Log.v(Constants.TAG, "Connection closed")
                 } catch (ioException: IOException) {
                     Log.e(Constants.TAG, "An exception has occurred: ${ioException.message}")
                 }
             }
         }
    }
}

