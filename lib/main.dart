import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:method_channel/design_patterns/factory.dart';
import 'package:method_channel/design_patterns/slider.dart';

void main() {
  //Employee employee = Employee(EmployeeType.programmer);
  Employee employee2 = FactoryMethod.getEmployee('officer');
  employee2.work();
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Demo',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
      ),
      home: DismissibleExample(),
    );
  }
}

class MyWidget extends StatelessWidget {
  const MyWidget({super.key});

  static const platform = MethodChannel('com.example.method_channel');

  Future<void> _ussdCode(String number) async {
    try {
      final int result = await platform.invokeMethod('dialWithEncryptedData', {
        'fourteenDigitNumber': number,
      });
      debugPrint('Result: $result');
    } on PlatformException catch (e) {
      debugPrint('Error: ${e.message}');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: ElevatedButton(
          onPressed: () async {
            const String number = "12345678901234";
            try {
              await _ussdCode(number);
            } catch (e) {
              debugPrint('Error: $e');
              ScaffoldMessenger.of(
                context,
              ).showSnackBar(SnackBar(content: Text('Error: $e')));
            }
          },
          child: Text('Get USSD Code'),
        ),
      ),
    );
  }
}

class UssdDialer {
  static const MethodChannel _channel = MethodChannel(
    'com.example.method_channel/ussd',
  );

  static Future<void> dialUssdWithEncryptedData(
    String fourteenDigitNumber,
  ) async {
    try {
      final results = await _channel.invokeMethod('dialWithEncryptedData', {
        'fourteenDigitNumber': fourteenDigitNumber,
      });
      debugPrint('Flutter results: $results');
    } on PlatformException catch (e) {
      debugPrint('Error dialing USSD: ${e.message}');
      throw 'Failed to dial USSD: ${e.message}';
    }
  }
}

class UssdDialerExample extends StatelessWidget {
  const UssdDialerExample({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('USSD Dialer')),
      body: Center(
        child: ElevatedButton(
          onPressed: () async {
            //const String fourteenDigitNumber = "1441004803213";
            // const String fourteenDigitNumber = "133500331365902712492659581768125";
            const String fourteenDigitNumber = "133500331365902712492659581768";
            try {
              await UssdDialer.dialUssdWithEncryptedData(fourteenDigitNumber);
            } catch (e) {
              ScaffoldMessenger.of(
                context,
              ).showSnackBar(SnackBar(content: Text('Error: $e')));
            }
          },
          child: const Text('Dial USSD Code'),
        ),
      ),
    );
  }
}
