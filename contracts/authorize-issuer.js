const { ethers } = require("hardhat");

async function main() {
    // Contract address from deployment
    const contractAddress = "0x5FbDB2315678afecb367f032d93F642f64180aa3";
    
    // Account to authorize as issuer (Account 0 from new Ganache workspace)
    const issuerToAuthorize = "0x000352af44dea06F01a5c5419429bEe972a68779";
    
    console.log("Authorizing issuer account...");
    console.log("Contract address:", contractAddress);
    console.log("Issuer to authorize:", issuerToAuthorize);
    
    // Get accounts from Hardhat
    const accounts = await ethers.getSigners();
    const ownerAccount = accounts[0]; // Account 0 is the contract owner
    
    console.log("Using owner account:", ownerAccount.address);
    
    // Get the contract factory and connect with owner account
    const CredentialContract = await ethers.getContractFactory("CredentialContract");
    const contract = CredentialContract.attach(contractAddress).connect(ownerAccount);
    
    // Check if already authorized
    const isAlreadyAuthorized = await contract.isAuthorizedIssuer(issuerToAuthorize);
    console.log("Is already authorized:", isAlreadyAuthorized);
    
    if (!isAlreadyAuthorized) {
        // Authorize the issuer
        console.log("Authorizing issuer...");
        const tx = await contract.authorizeIssuer(issuerToAuthorize);
        console.log("Transaction hash:", tx.hash);
        
        // Wait for transaction confirmation
        const receipt = await tx.wait();
        console.log("Transaction confirmed in block:", receipt.blockNumber);
        
        // Verify authorization
        const isNowAuthorized = await contract.isAuthorizedIssuer(issuerToAuthorize);
        console.log("Is now authorized:", isNowAuthorized);
        
        if (isNowAuthorized) {
            console.log("✅ Issuer authorized successfully!");
        } else {
            console.log("❌ Authorization failed!");
        }
    } else {
        console.log("✅ Issuer is already authorized!");
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error("❌ Error:", error);
        process.exit(1);
    });