<?php
/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * All rights reserved.
 * This source code is licensed under the license found in the LICENSE file.
 */
require __DIR__.'/bootstrap.php';

// Simulate the dependency's 1.3.1 PSR-4 loader: constants become available
// only when ParamBuilder is loaded. This checks bootstrap order, not hashing.
$builder_loaded = false;
spl_autoload_register(function ($class) use (&$builder_loaded) {
  if ($class === 'FacebookAds\\ParamBuilder') {
    $builder_loaded = true;
    require __DIR__.'/fixtures/pii_dependency.php';
  }
});
check(!class_exists('FacebookAds\\PII_DATA_TYPE'), 'Start with unloaded constants.');
$payload = (new FacebookAds\Object\ServerSide\UserData())
  ->setEmail('shopper@example.com')->normalize();
check($builder_loaded, 'Normalization must bootstrap the old dependency.');
check($payload['em'] === array('fixture-email'), 'Normalization reaches PIIUtils.');
echo "PII autoload regression passed without Event::setRequestContext().\n";
