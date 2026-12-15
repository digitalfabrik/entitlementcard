import 'package:ehrenamtskarte/identification/util/card_info_utils.dart';
import 'package:ehrenamtskarte/proto/card.pb.dart';

String applicationUrlForCardExtension({
  required String applicationUrl,
  required CardInfo cardInfo,
  String? applicationQueryKeyName,
  String? applicationQueryKeyBirthday,
  String? applicationQueryKeyReferenceNumber,
}) {
  if (applicationQueryKeyName != null &&
      applicationQueryKeyBirthday != null &&
      applicationQueryKeyReferenceNumber != null) {
    final parsedUrl = Uri.parse(applicationUrl);
    final queryParams = {
      applicationQueryKeyName: cardInfo.fullName,
      applicationQueryKeyBirthday: getFormattedBirthday(cardInfo),
      applicationQueryKeyReferenceNumber: cardInfo.extensions.hasExtensionKoblenzReferenceNumber()
          ? cardInfo.extensions.extensionKoblenzReferenceNumber.referenceNumber
          : null,
    };
    return parsedUrl.replace(queryParameters: queryParams).toString();
  }
  return applicationUrl;
}
