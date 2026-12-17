<?php
/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * All rights reserved.
 * This source code is licensed under the license found in the LICENSE file.
 */
namespace FacebookAds;

class PII_DATA_TYPE {
  const EMAIL = 'email';
  const PHONE = 'phone';
  const GENDER = 'gender';
  const DATE_OF_BIRTH = 'date_of_birth';
  const LAST_NAME = 'last_name';
  const FIRST_NAME = 'first_name';
  const CITY = 'city';
  const STATE = 'state';
  const ZIP_CODE = 'zip_code';
  const COUNTRY = 'country';
  const EXTERNAL_ID = 'external_id';
}
class ParamBuilder {}
class PIIUtils {
  public static function getNormalizedAndHashedPII($value, $type) {
    return 'fixture-'.$type;
  }
}
