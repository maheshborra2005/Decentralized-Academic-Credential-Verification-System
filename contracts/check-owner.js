const { ethers } = require("hardhat");

async function main() {
    // Contract address from deployment
    const contractAddress = "0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4";
    
    console.log("Checking contract owner...");
    console.log("Contract address:", contractAddress);
    
    // Get the contract factory
    const CredentialContract = await ethers.getContractFactory("CredentialContract");
    
    // Connect to the deployed contract
    const contract = CredentialContract.attach(contractAddress);
    
    // Get the contract owner
    const owner = await contract.owner();
    console.log("Contract owner:", owner);
    
    // Check available accounts
    const accounts = await ethers.getSigners();
    console.log("Available accounts:");
    for (let i = 0; i < accounts.length; i++) {
        console.log(`Account ${i}: ${accounts[i].address}`);
        if (accounts[i].address.toLowerCase() === owner.toLowerCase()) {
            console.log(`  ✅ This is the contract owner!`);
        }
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error("❌ Error:", error);
        process.exit(1);
    });