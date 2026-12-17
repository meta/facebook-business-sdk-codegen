<?php
/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * All rights reserved.
 * This source code is licensed under the license found in the LICENSE file.
 */

// These focused checks do not require PHPUnit or live API credentials.
spl_autoload_register(function ($class) {
  $prefix = 'FacebookAds\\';
  if (strpos($class, $prefix) !== 0) {
    return;
  }
  $path = __DIR__.'/../../src/FacebookAds/'
    .str_replace('\\', '/', substr($class, strlen($prefix))).'.php';
  if (is_file($path)) {
    require_once $path;
  }
});

function check($condition, $message) {
  if (!$condition) {
    throw new RuntimeException($message);
  }
}
