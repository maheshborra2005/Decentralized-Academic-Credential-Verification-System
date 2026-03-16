# Ganache Wallet Configuration

## Updated Configuration Summary

The system has been updated with the new Ganache wallet addresses you provided.

### University Issuer Wallets

| University | Short Code | Issuer Wallet Address | Private Key |
|------------|------------|----------------------|-------------|
| Tech University | TU | `0x397e8B24C444596Ecf7c289BD4014Dd5c8F1b5EE` | `0xae489c979ef5aa7586b8c5b665e211786f54341f7db73a69b3d29c7695187b52` |
| Massachusetts Institute of Technology | MIT | `0xBc9EcE0B5097E85ac65181e355E71c954C093BB7` | `0xfc873d0ed38ecc8bd6ef1dc329fe5f3787f841699bb165d13d9a33defd08480c` |
| Oxford University | OXF | `0x9C0bf486A1E14F137D011fF928F770b1fb19a4e5` | `0x65ffb5ce23e666f633826b1c283e750d4cf1ee3b40aa77e33024ef8415b1deb3` |
| Stanford University | STAN | NULL | Not configured |

### Student Wallets

| Student Name | Email | Wallet Address |
|--------------|-------|----------------|
| John Doe | john.doe@student.tu.edu | `0x70997970C51812dc3A010C7d01b50e0d17dc79C8` |
| Jane Smith | jane.smith@student.tu.edu | `0x3C44CdDdB6a900fa2b585dd299e03d12FA4293BC` |
| Alice Johnson | alice.johnson@student.tu.edu | `0x90F79bf6EB2c4f870365E785982E1f101E93b906` |
| Bob Wilson | bob.wilson@student.tu.edu | `0x15d34AAf54267DB7D7c367839AAf71A00a2C6A65` |
| Your MetaMask | your.email@example.com | `0xa3351dc65e606af133f22ea430fa692b0de0bd26` |
| Ganache Account 5 | account5@example.com | `0xADa6A9efBdf73a9aa3827143fE62bBd731bA9F59` |
| Ganache Account 6 | account6@example.com | `0x978725a093Cae56E02c3e73b3A0930D50C1435a2` |
| Ganache Account 7 | account7@example.com | `0xA3Ca895040d5499D9526E6bFEEc4e6c36Ae5FEa7` |

### Additional Ganache Private Keys

For reference, here are the private keys for the new accounts:

| Address | Private Key |
|---------|-------------|
| `0xADa6A9efBdf73a9aa3827143fE62bBd731bA9F59` | `0x87606bf80b6e911b35beda7b8ba6e52d8c311745ef2c8163161b979ff42fd7e3` |
| `0x978725a093Cae56E02c3e73b3A0930D50C1435a2` | `0xcf414e20cf5e8025f0ce0411954350c5164efd4cb180927260f478821b326a16` |
| `0xA3Ca895040d5499D9526E6bFEEc4e6c36Ae5FEa7` | `0xf071e6087d86a147709e6659f7e0619063ecb3e9bfd5cdb424170779a35d5f8a` |

## Configuration Updates Made

1. **Database Updates**:
   - Updated `universities` table with new issuer wallet addresses
   - Updated `students` table with Ganache-compatible wallet addresses

2. **Backend Configuration**:
   - Updated `application.yml` with new private keys mapping
   - Restarted backend service to pick up new configuration

3. **Smart Contract**:
   - Contract address: `0x59952a300FBe1e41846389516e67Bcc36b1E979f`
   - Primary private key updated to TU's private key

## System Status

✅ **Backend**: Running on port 8081 with updated configuration
✅ **Frontend**: Running on port 3000
✅ **Database**: Reset and updated with new wallet addresses
✅ **Blockchain**: Connected to Ganache with new wallet configuration
✅ **Verification Service**: Working correctly

## Next Steps

The system is now ready for:
1. **Credential Issuance**: Issue credentials for TU, MIT, or OXF universities
2. **Wallet-based Authentication**: Students can authenticate using their wallet addresses
3. **Verification Testing**: Test the new transaction hash + college code verification approach

## Important Notes

- **TU (Tech University)** is the primary university for testing with full configuration
- **MIT and OXF** are configured and ready for credential issuance
- **STAN** is available but needs wallet configuration if you want to use it
- All student accounts are configured with realistic Ganache wallet addresses
- The system uses the new verification approach (transaction hash + college code)