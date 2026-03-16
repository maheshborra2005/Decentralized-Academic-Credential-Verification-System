# Academic Credential Verification System - Sample Data Summary

This document provides a comprehensive overview of all sample data available in the system for testing credential issuing and other functionalities.

## 🏛️ Universities (9 Total)

| University ID | Name | Short Code | Country | Issuer Wallet |
|---------------|------|------------|---------|---------------|
| 1 | Tech University | TU | USA | 0x742d35Cc6634C0532925a3b8D4C9db96C4b5Da95 |
| 2 | Massachusetts Institute of Technology | MIT | USA | 0x1111111111111111111111111111111111111111 |
| 3 | Stanford University | STAN | USA | 0x2222222222222222222222222222222222222222 |
| 4 | University of Oxford | OXF | UK | 0x3333333333333333333333333333333333333333 |
| 5 | Indian Institute of Technology Delhi | IITD | India | 0x4444444444444444444444444444444444444444 |
| 6 | University of Toronto | UOT | Canada | 0x5555555555555555555555555555555555555555 |
| 7 | National University of Singapore | NUS | Singapore | 0x6666666666666666666666666666666666666666 |
| 8 | ETH Zurich | ETHZ | Switzerland | 0x7777777777777777777777777777777777777777 |
| 9 | University of Melbourne | UMEL | Australia | 0x8888888888888888888888888888888888888888 |

## 👥 Students (42 Total)

### Sample Students by University:

**MIT Students:**
- Alice Johnson (alice.johnson@mit.edu) - Student ID: 3
- Julia Kim (julia.kim@mit.edu) - Student ID: 10
- Samuel Jackson (samuel.jackson@mit.edu) - Student ID: 19
- Yuki Sato (yuki.sato@mit.edu) - Student ID: 30
- Hiroshi Tanaka (hiroshi.tanaka@mit.edu) - Student ID: 39

**Stanford Students:**
- Bob Smith (bob.smith@stanford.edu) - Student ID: 4
- Kevin Lee (kevin.lee@stanford.edu) - Student ID: 11
- Tina Turner (tina.turner@stanford.edu) - Student ID: 20
- Robert Kim (robert.kim@stanford.edu) - Student ID: 31
- Elena Petrov (elena.petrov@stanford.edu) - Student ID: 40

**Oxford Students:**
- Charlie Brown (charlie.brown@oxford.ac.uk) - Student ID: 5
- Laura Martinez (laura.martinez@oxford.ac.uk) - Student ID: 12
- Sophie Martin (sophie.martin@oxford.ac.uk) - Student ID: 32

**IIT Delhi Students:**
- Diana Prince (diana.prince@iitd.ac.in) - Student ID: 6
- Michael Thompson (michael.thompson@iitd.ac.in) - Student ID: 13
- Raj Patel (raj.patel@iitd.ac.in) - Student ID: 33

**University of Toronto Students:**
- Edward Wilson (edward.wilson@utoronto.ca) - Student ID: 7
- Nina Patel (nina.patel@utoronto.ca) - Student ID: 14
- Anna Kowalski (anna.kowalski@utoronto.ca) - Student ID: 34

**NUS Students:**
- Fiona Chen (fiona.chen@nus.edu.sg) - Student ID: 8
- Oscar Garcia (oscar.garcia@nus.edu.sg) - Student ID: 15
- Hassan Ali (hassan.ali@nus.edu.sg) - Student ID: 35

**ETH Zurich Students:**
- George Miller (george.miller@ethz.ch) - Student ID: 9
- Paula White (paula.white@ethz.ch) - Student ID: 16
- Marie Dubois (marie.dubois@ethz.ch) - Student ID: 36

**University of Melbourne Students:**
- Hannah Davis (hannah.davis@unimelb.edu.au) - Student ID: 10
- Quinn Taylor (quinn.taylor@unimelb.edu.au) - Student ID: 17
- Tom Anderson (tom.anderson@unimelb.edu.au) - Student ID: 37

**Tech University Students:**
- Nithesh Kumar (nithesh@student.techuniversity.edu) - Student ID: 1
- MAHESH (knithesh@gamil.com) - Student ID: 2
- Ivan Rodriguez (ivan.rodriguez@techuniversity.edu) - Student ID: 9
- Rachel Green (rachel.green@techuniversity.edu) - Student ID: 18
- Carlos Rodriguez (carlos.rodriguez@techuniversity.edu) - Student ID: 29
- Isabella Garcia (isabella.garcia@techuniversity.edu) - Student ID: 38

## 👨‍💼 Operational Users (4 Total)

| User ID | Email | Role | University | Password |
|---------|-------|------|------------|----------|
| 1 | admin@techuniversity.edu | ADMIN | Tech University | Admin123! |
| 2 | issuer@techuniversity.edu | ISSUER | Tech University | Issuer123! |
| 3 | verifier@techuniversity.edu | VERIFIER | Tech University | Verifier123! |
| 4 | verifier@techuniversity.edu | VERIFIER | Tech University | Verifier123! |

**Note:** Additional operational users can be created for other universities using the admin interface.

## 🎓 Issued Credentials (5 Total)

### Tech University (TU) - 2 Credentials
1. **Nithesh Kumar** - B.Tech in CSE (Credential ID: 1)
   - Official Reg ID: 22UECS03
   - GPA: 2.96
   - Blockchain Hash: 86f182b128916e456b1a8289f11ccea8b47328154762769eee6ed505174c2f22

2. **Student 2** - Additional credential (Credential ID: 2)

### MIT - 1 Credential
1. **Alice Johnson** - Computer Science with AI Specialization (Credential ID: 1)
   - Official Reg ID: MIT2024001
   - GPA: 3.85
   - Graduation: 2024-05-15
   - Blockchain Hash: 8aef7d7722788bc4aa7a8eea43ed1c41a1b0bac43831b9c6eecf66566a64c0dc

### Stanford (STAN) - 1 Credential
1. **Bob Smith** - Electrical Engineering (Credential ID: 1)
   - Official Reg ID: STAN2024002
   - GPA: 3.92
   - Graduation: 2024-06-10
   - Blockchain Hash: b71f8ecd4e87e06fd85596b1fb34399ac3ceb6ba966becfb9f96fe7b553f1380

### Oxford (OXF) - 1 Credential
1. **Charlie Brown** - Business Administration with Finance Specialization (Credential ID: 1)
   - Official Reg ID: OXF2024003
   - GPA: 3.78
   - Graduation: 2024-07-20
   - Blockchain Hash: ec2db98a95bcbd1b85d50855010d201905b29113e566cf2491e867292f2869c0

## 📊 Additional Sample Data

### Notifications (42 Total)
- System notifications for account creation
- Credential issuance notifications
- Verification request notifications
- Profile update reminders
- Security alerts

### Audit Logs (30 Total)
- User login activities
- Credential issuance events
- Profile updates
- System operations
- Security events

### Transaction Records (12 Total)
- Blockchain transaction records for credential operations
- Gas usage and pricing information
- Transaction status tracking
- Block number references

## 🧪 Testing Scenarios

### 1. Credential Issuing
You can issue credentials for any of the 42 students across 9 universities. Each university has its own credential table (e.g., `credentials_mit`, `credentials_stan`, etc.).

### 2. Multi-University Testing
Test credential issuing across different universities:
- MIT: Computer Science, AI, Engineering programs
- Stanford: Engineering, Business programs
- Oxford: Business, Finance, Liberal Arts programs
- IIT Delhi: Engineering, Technology programs
- And more...

### 3. User Role Testing
- **Admin**: Create new staff users, manage system settings
- **Issuer**: Issue credentials, manage student records
- **Verifier**: Verify credentials, access verification reports
- **Student**: View credentials, share credentials, manage profile

### 4. Blockchain Integration Testing
- All credentials are stored on Ganache blockchain
- Transaction hashes are recorded
- Smart contract interactions are logged

## 🔑 Login Credentials for Testing

### Operational Users
- **Admin**: admin@techuniversity.edu / Admin123!
- **Issuer**: issuer@techuniversity.edu / Issuer123!
- **Verifier**: verifier@techuniversity.edu / Verifier123!

### Students (Sample)
Students can register themselves or use existing accounts:
- alice.johnson@mit.edu
- bob.smith@stanford.edu
- charlie.brown@oxford.ac.uk
- diana.prince@iitd.ac.in
- And 38 more...

## 🚀 Quick Start for Testing

1. **Login as Issuer**: Use issuer@techuniversity.edu / Issuer123!
2. **Select a Student**: Choose from any of the 42 available students
3. **Issue Credential**: Fill in degree details and issue
4. **Verify on Blockchain**: Check transaction hash on Ganache
5. **Test Verification**: Login as verifier to verify issued credentials

## 📈 Database Statistics

- **Universities**: 9 (covering major regions: USA, UK, India, Canada, Singapore, Switzerland, Australia)
- **Students**: 42 (distributed across all universities)
- **Operational Users**: 4 (expandable through admin interface)
- **Credentials**: 5 (across 4 different universities)
- **Notifications**: 42 (various types for testing)
- **Audit Logs**: 30 (comprehensive activity tracking)
- **Transaction Records**: 12 (blockchain transaction history)

This comprehensive sample data provides a robust foundation for testing all aspects of the Academic Credential Verification System, from basic credential issuing to complex multi-university scenarios and blockchain integration.