const int ldrPin = A0;
const int ledPin = 9;
void setup() {
  pinMode(ledPin, OUTPUT);
  Serial.begin(9600);
}
void loop() {
  int lightReading = analogRead(ldrPin);
  int brightness = map(lightReading, 0, 1023, 255, 0);
  analogWrite(ledPin, brightness);
  Serial.print("LDR: ");
  Serial.print(lightReading);
  Serial.print("  LED brightness: ");
  Serial.println(brightness);
  delay(100);
}