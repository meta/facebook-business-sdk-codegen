/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.facebook.ads.sdk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.facebook.ads.sdk.serverside.EventRequest;
import com.google.common.util.concurrent.ListenableFuture;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Test;

public class AsyncResponseFailureTest {
  private static final String ERROR = "{\"error\":{\"message\":\"Invalid token\",\"code\":190}}";

  private OkHttpClient clientReturning(final Response response) {
    OkHttpClient client = mock(OkHttpClient.class);
    final Call call = mock(Call.class);
    when(client.newCall(any(Request.class))).thenReturn(call);
    doAnswer(invocation -> {
      Callback callback = invocation.getArgument(0);
      callback.onResponse(call, response);
      return null;
    }).when(call).enqueue(any(Callback.class));
    return client;
  }

  private Response response(int status, String body) {
    return new Response.Builder().request(new Request.Builder()
        .url("https://graph.facebook.com/test").build())
        .protocol(Protocol.HTTP_1_1).code(status).message("test")
        .header("x-fb-trace-id", "trace123")
        .body(ResponseBody.create(MediaType.parse("application/json"), body)).build();
  }

  @Test
  public void capiHttpErrorsFailTheFutureInsteadOfReturningNullFields() throws Exception {
    OkHttpClient previous = APIRequest.DefaultAsyncRequestExecutor.client;
    APIRequest.DefaultAsyncRequestExecutor.client = clientReturning(response(400, ERROR));
    try {
      APIContext context = new APIContext("token", null, null, false);
      try {
        new EventRequest("pixel123", context).executeAsync().get(1, TimeUnit.SECONDS);
        fail("Expected a failed future");
      } catch (ExecutionException e) {
        assertTrue(e.getCause() instanceof APIException.FailedRequestException);
        APIException error = (APIException) e.getCause();
        assertEquals(ERROR, error.getRawResponse());
        assertTrue(error.getHeader().contains("trace123"));
      }
    } finally {
      APIRequest.DefaultAsyncRequestExecutor.client = previous;
    }
  }

  @Test
  public void successfulAsyncResponsesArePreserved() throws Exception {
    Request request = new Request.Builder().url("https://graph.facebook.com/test").build();
    APIRequest.ResponseWrapper result = APIRequest.RequestHelper.invoke(
        clientReturning(response(200, "{\"id\":\"123\"}")), request).get(1, TimeUnit.SECONDS);
    assertEquals("{\"id\":\"123\"}", result.getBody());
  }

  @Test
  public void responseBodyReadFailuresCompleteTheFuture() throws Exception {
    ResponseBody body = mock(ResponseBody.class);
    when(body.string()).thenThrow(new IOException("body read failed"));
    Response response = response(200, "").newBuilder().body(body).build();
    Request request = new Request.Builder().url("https://graph.facebook.com/test").build();
    ListenableFuture<APIRequest.ResponseWrapper> result = APIRequest.RequestHelper.invoke(
        clientReturning(response), request);
    try {
      result.get(1, TimeUnit.SECONDS);
      fail("Expected a failed future");
    } catch (ExecutionException e) {
      assertTrue(e.getCause() instanceof APIException.FailedRequestException);
      assertEquals("body read failed", e.getCause().getCause().getMessage());
    }
  }
}
