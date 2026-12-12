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
import static org.junit.Assert.assertFalse;

import com.google.gson.JsonParser;
import java.util.Map;
import org.junit.Test;

public class TargetingAutomationRoundTripTest {
  @Test
  public void integerSettingsRoundTripThroughSavedAudience() {
    APIContext context = new APIContext("token", null, null, false);
    String json = "{\"id\":\"123\",\"targeting\":{\"targeting_automation\":"
        + "{\"individual_setting\":{\"geo\":1}}}}";
    SavedAudience audience = SavedAudience.loadJSON(json, context, "header");
    Targeting targeting = audience.getFieldTargeting();
    Map<?, ?> settings = (Map<?, ?>) targeting.getFieldTargetingAutomation()
        .getFieldIndividualSetting();
    assertEquals("1", settings.get("geo").toString());
    assertFalse(targeting.toString().contains("1.0"));
    assertEquals(1, JsonParser.parseString(targeting.toString()).getAsJsonObject()
        .getAsJsonObject("targeting_automation").getAsJsonObject("individual_setting")
        .get("geo").getAsInt());
  }

  @Test
  public void fractionsLargeIntegersAndNullArePreserved() {
    APIContext context = new APIContext("token", null, null, false);
    String json = "{\"individual_setting\":{\"nested\":[1,1.25,9007199254740993,null]}}";
    TargetingAutomation value = TargetingAutomation.loadJSON(json, context, null);
    assertEquals(JsonParser.parseString(json), JsonParser.parseString(value.toString()));
    assertEquals("[1,1.25,9007199254740993,null]", JsonParser.parseString(value.toString())
        .getAsJsonObject().getAsJsonObject("individual_setting").get("nested").toString());
  }
}
