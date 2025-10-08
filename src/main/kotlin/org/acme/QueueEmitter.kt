package org.acme

import io.quarkus.logging.Log
import io.smallrye.mutiny.Multi
import io.smallrye.mutiny.Uni
import io.smallrye.mutiny.replaceWithUnit
import io.smallrye.mutiny.uni
import org.eclipse.microprofile.reactive.messaging.Incoming
import org.eclipse.microprofile.reactive.messaging.Message
import org.eclipse.microprofile.reactive.messaging.Outgoing

class QueueEmitter {

  // This example is not working when trying to run application
  // Exception:  jakarta.enterprise.inject.spi.DefinitionException: SRMSG00051: Invalid method annotated with @Incoming: org.acme.QueueEmitter#receiveMulti - The signature is not supported. The method consumes a `Message`, so the returned type must be `CompletionStage<Void>` or `Uni<Void>`.
//  @Incoming("test")
//  fun receiveMulti(message: Message<List<String>>): Multi<String> {
//    // in one message we receive list of items to process
//    Log.info("Received message: ${message.payload}")
//
//    return Multi.createFrom().iterable(message.payload)
//      .call { data -> businessProcess(data) }
//      // we want to return multi here so it is subscribed by quarkus in prod setup, result can be omitted
//  }

  // This example is working fine
  @Incoming("test")
  fun receiveUni(message: Message<List<String>>): Uni<Unit> {
    // in one message we receive list of items to process
    Log.info("Received message: ${message.payload}")

    return Multi.createFrom().iterable(message.payload)
      .call { data -> businessProcess(data) }
      .collect().last()
      .replaceWithUnit() // last 2 lines are needed to artificially create uni from multi
  }

  private fun businessProcess(input: String): Uni<String> {
    return uni { input.lowercase() }
      .invoke { res -> Log.info("Processed data: $res") }
  }

  // channel that emulate reading from external queue
  @Outgoing("test")
  fun emitMessage(): Multi<List<String>> {
    return Multi.createFrom().items(
      listOf("A", "B", "C"),
      listOf("D", "E", "F")
    )
  }
}
