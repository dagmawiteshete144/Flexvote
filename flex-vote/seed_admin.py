import sys
import os

try:
    import firebase_admin
    from firebase_admin import credentials, auth, firestore
except ImportError:
    print("Error: firebase-admin library is not installed.")
    print("Please install it by running: pip install firebase-admin")
    sys.exit(1)

def main():
    print("===============================================")
    print("      FlexVote Admin Seeding Utility           ")
    print("===============================================")

    # Look for service account json in the current directory
    json_files = [f for f in os.listdir('.') if f.endswith('.json') and f != 'google-services.json']
    
    if not json_files:
        print("\n[!] Firebase Service Account private key not found in the current directory.")
        print("To generate one:")
        print(" 1. Go to Firebase Console -> Project Settings -> Service Accounts.")
        print(" 2. Click 'Generate new private key' and download the JSON file.")
        print(" 3. Place that downloaded JSON file in this folder and rename it to 'service-account.json'.")
        print("\nAlternatively, you can just:")
        print(" - Register a normal account on the app's sign-up screen.")
        print(" - Open Firebase Console -> Firestore Database -> 'users' collection.")
        print(" - Change the 'role' field of your document from 'VOTER' to 'ADMIN' and 'status' to 'APPROVED'.")
        sys.exit(1)

    cred_file = json_files[0]
    print(f"\n[+] Using credentials file: {cred_file}")

    try:
        cred = credentials.Certificate(cred_file)
        firebase_admin.initialize_app(cred)
        db = firestore.client()
    except Exception as e:
        print(f"Error initializing Firebase Admin SDK: {e}")
        sys.exit(1)

    email = input("\nEnter Admin Email: ").strip()
    password = input("Enter Admin Password: ").strip()
    fullname = input("Enter Admin Full Name: ").strip()
    national_id = input("Enter Admin National ID: ").strip()
    phone = input("Enter Admin Phone Number: ").strip()

    if len(password) < 6:
        print("Error: Password must be at least 6 characters.")
        sys.exit(1)

    print("\nCreating admin account...")
    try:
        # Create user in Firebase Auth
        user_record = auth.create_user(
            email=email,
            password=password,
            display_name=fullname
        )
        uid = user_record.uid
        print(f"[+] Successfully created Firebase Auth user with UID: {uid}")

        # Store profile in Firestore
        user_data = {
            "userId": uid,
            "fullName": fullname,
            "nationalId": national_id,
            "phone": phone,
            "email": email,
            "regionId": "addis_ababa",
            "regionName": "Addis Ababa",
            "role": "ADMIN",
            "status": "APPROVED"
        }

        db.collection("users").document(uid).set(user_data)
        print("[+] Successfully seeded Admin profile in Firestore 'users' collection!")
        print("\nYou can now log in to the FlexVote app using these admin credentials!")

    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
