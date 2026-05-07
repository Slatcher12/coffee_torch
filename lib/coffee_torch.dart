import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class CoffeeTorch {
  static const _channel = MethodChannel('coffee_torch');

  static Future<void> toggle(BuildContext context) async {
    if (defaultTargetPlatform != TargetPlatform.android) {
      await _showUnsupportedDialog(context);
      return;
    }
    await _channel.invokeMethod<void>('toggle');
  }

  static Future<void> turnOn() => _channel.invokeMethod<void>('turnOn');

  static Future<void> turnOff() => _channel.invokeMethod<void>('turnOff');

  static Future<void> _showUnsupportedDialog(BuildContext context) =>
      showDialog<void>(
        context: context,
        builder: (_) => AlertDialog(
          title: const Text('Not Supported'),
          content: const Text(
            'Flashlight control is only available on Android.',
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('OK'),
            ),
          ],
        ),
      );
}
